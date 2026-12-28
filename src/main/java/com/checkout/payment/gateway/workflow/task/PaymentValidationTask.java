package com.checkout.payment.gateway.workflow.task;

import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import com.checkout.payment.gateway.workflow.WorkflowTask;
import com.checkout.payment.gateway.workflow.context.ProcessPaymentContext;
import java.time.DateTimeException;
import java.time.YearMonth;
import java.util.Currency;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class PaymentValidationTask implements WorkflowTask<ProcessPaymentContext> {

  private static final Set<String> ISO_CURRENCY_CODES = Currency.getAvailableCurrencies().stream()
      .map(Currency::getCurrencyCode)
      .collect(Collectors.toUnmodifiableSet());

  @Override
  public void execute(ProcessPaymentContext context) {
    ProcessPaymentRequest request = context.getRequest();

    if (request == null) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Payment request is required");
    }
    if (request.getClient() == null) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR, "Client is required");
    }
    if (StringUtils.isBlank(request.getRequestKey())) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Request key is required as the idempotency key");
    }
    if (request.getCardNumber() == null
        || !request.getCardNumber().replaceAll("[\\s-]", "").matches("\\d{14,19}")) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Card number must contain 14 to 19 digits");
    }

    validateExpiryDate(request);
    validateCurrency(request.getCurrency());

    if (request.getAmount() == null || request.getAmount() <= 0) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Amount must be a positive integer");
    }
    if (request.getCvv() == null || !request.getCvv().matches("\\d{3,4}")) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "CVV must contain 3 or 4 digits");
    }
  }

  private void validateExpiryDate(ProcessPaymentRequest request) {
    if (request.getExpiryMonth() == null || request.getExpiryYear() == null) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Expiry month and year are required");
    }

    try {
      YearMonth expiryDate = YearMonth.of(request.getExpiryYear(), request.getExpiryMonth());
      if (!expiryDate.isAfter(YearMonth.now())) {
        throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
            "Card expiry date must be in the future");
      }
    } catch (DateTimeException exception) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Invalid expiry month or year");
    }
  }

  private void validateCurrency(String currency) {
    if (currency == null || currency.length() != 3) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Currency must contain exactly 3 characters");
    }
    if (!ISO_CURRENCY_CODES.contains(currency.toUpperCase(Locale.ROOT))) {
      throw new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR,
          "Currency must be a valid ISO 4217 currency code");
    }
  }
}
