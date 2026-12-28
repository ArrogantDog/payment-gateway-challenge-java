package com.checkout.payment.gateway.workflow.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.checkout.payment.gateway.client.BankAuthResponse;
import com.checkout.payment.gateway.client.BankClient;
import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.enums.ClientEnum;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.helper.DBHelper;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import com.checkout.payment.gateway.workflow.context.ProcessPaymentContext;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class BankAuthTaskTest {
  @Mock
  private BankClient bankClient;

  @Mock
  private DBHelper dbHelper;

  @InjectMocks
  private BankAuthTask bankAuthTask;

  @Test
  void updateFailureIsRetriedWithoutCallingBankAgain() {
    when(bankClient.authorize(any()))
        .thenReturn(ResponseEntity.ok(new BankAuthResponse(true, "auth-code")));
    when(dbHelper.updatePaymentAndInsertOutbox(any(), any()))
        .thenThrow(new IllegalStateException("storage unavailable"));

    ProcessPaymentContext context = new ProcessPaymentContext(
        new ProcessPaymentRequest()
            .client(com.checkout.payment.gateway.model.ClientEnum.EBAY)
            .requestKey(UUID.randomUUID().toString())
            .cardNumber("2222405343248877")
            .expiryMonth(12)
            .expiryYear(2099)
            .currency("GBP")
            .amount(100)
            .cvv("123"));
    context.setPayment(new Payment(
        UUID.randomUUID(),
        ClientEnum.EBAY,
        "request-key",
        PaymentStatus.CREATED,
        "8877",
        12,
        2099,
        "GBP",
        100));

    IllegalStateException exception = assertThrows(
        IllegalStateException.class,
        () -> bankAuthTask.execute(context));

    assertEquals("storage unavailable", exception.getMessage());
    verify(bankClient, times(1)).authorize(any());
    verify(dbHelper, times(1)).updatePaymentAndInsertOutbox(any(), any());
  }
}
