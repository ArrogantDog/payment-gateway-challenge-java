package com.checkout.payment.gateway.workflow.task;

import com.checkout.payment.gateway.client.BankAuthRequest;
import com.checkout.payment.gateway.client.BankAuthResponse;
import com.checkout.payment.gateway.client.BankClient;
import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.checkout.payment.gateway.helper.DBHelper;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import com.checkout.payment.gateway.model.event.PaymentStatusUpdateEvent;
import com.checkout.payment.gateway.workflow.WorkflowTask;
import com.checkout.payment.gateway.workflow.context.ProcessPaymentContext;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

@Component
public class BankAuthTask implements WorkflowTask<ProcessPaymentContext> {
  @Autowired
  private BankClient bankClient;

  @Autowired
  private DBHelper dbHelper;

  @Override
  public void execute(ProcessPaymentContext context) {
    Payment payment = context.getPayment();

    BankAuthRequest bankRequest = createBankAuthRequest(context.getRequest());
    ResponseEntity<BankAuthResponse> bankResponse = invokeBank(bankRequest);
    PaymentStatus finalStatus = resolvePaymentStatus(bankResponse);

    Payment updatedPayment = payment.withStatus(finalStatus);
    PaymentStatusUpdateEvent event = PaymentStatusUpdateEvent.from(updatedPayment);
    updatedPayment = dbHelper.updatePaymentAndInsertOutbox(updatedPayment, event);
    context.setPayment(updatedPayment);
  }

  private ResponseEntity<BankAuthResponse> invokeBank(BankAuthRequest request) {
    try {
      return bankClient.authorize(request);
    } catch (ResourceAccessException exception) {
      throw new PaymentGatewayException(
          PaymentGatewayError.BANK_TIMEOUT_ERROR,
          "Bank authorization request timed out",
          exception);
    } catch (RestClientException exception) {
      throw new PaymentGatewayException(
          PaymentGatewayError.BANK_INVALID_RESPONSE_ERROR,
          "Unable to process the bank response",
          exception);
    }
  }

  private PaymentStatus resolvePaymentStatus(ResponseEntity<BankAuthResponse> response) {
    if (response == null) {
      throw new PaymentGatewayException(
          PaymentGatewayError.BANK_INVALID_RESPONSE_ERROR,
          "Bank returned a null response");
    }

    HttpStatusCode status = response.getStatusCode();

    if (status.is5xxServerError()) {
      throw new PaymentGatewayException(
          PaymentGatewayError.BANK_INTERNAL_SERVER_ERROR,
          "Bank returned HTTP status " + status.value());
    }

    if (!status.is2xxSuccessful()) {
      throw new PaymentGatewayException(
          PaymentGatewayError.BANK_INVALID_RESPONSE_ERROR,
          "Unexpected bank HTTP status " + status.value());
    }

    BankAuthResponse body = response.getBody();
    if (body == null) {
      throw new PaymentGatewayException(
          PaymentGatewayError.BANK_INVALID_RESPONSE_ERROR,
          "Bank returned a null response body");
    }
    if (body.getAuthorized() == null) {
      throw new PaymentGatewayException(
          PaymentGatewayError.BANK_INVALID_RESPONSE_ERROR,
          "Bank returned an invalid response body");
    }

    return body.getAuthorized() ? PaymentStatus.AUTHORIZED : PaymentStatus.DECLINED;
  }

  private BankAuthRequest createBankAuthRequest(ProcessPaymentRequest request) {
    return new BankAuthRequest(
        request.getCardNumber().replaceAll("[\\s-]", ""),
        "%02d/%04d".formatted(request.getExpiryMonth(), request.getExpiryYear()),
        request.getCurrency().toUpperCase(Locale.ROOT),
        request.getAmount(),
        request.getCvv());
  }

}
