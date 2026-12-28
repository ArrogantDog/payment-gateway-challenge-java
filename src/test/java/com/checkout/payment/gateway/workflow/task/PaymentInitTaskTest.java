package com.checkout.payment.gateway.workflow.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.enums.ClientEnum;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import com.checkout.payment.gateway.repository.PaymentRepository;
import com.checkout.payment.gateway.workflow.context.ProcessPaymentContext;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentInitTaskTest {
  @Mock
  private PaymentRepository paymentRepository;

  @InjectMocks
  private PaymentInitTask paymentInitTask;

  @Test
  void existingPaymentCompletesWorkflow() {
    ProcessPaymentContext context = context();
    Payment existingPayment = payment(PaymentStatus.AUTHORIZED);
    when(paymentRepository.findByClientAndRequestKey(ClientEnum.EBAY, "request-key"))
        .thenReturn(Optional.of(existingPayment));

    paymentInitTask.execute(context);

    assertSame(existingPayment, context.getPayment());
    assertEquals(PaymentStatus.AUTHORIZED, context.getPayment().getStatus());
    assertTrue(context.isWorkflowCompleted());
    verify(paymentRepository, never()).createIfAbsent(any());
  }

  @Test
  void newPaymentIsCreatedAndWorkflowContinues() {
    ProcessPaymentContext context = context();
    when(paymentRepository.findByClientAndRequestKey(ClientEnum.EBAY, "request-key"))
        .thenReturn(Optional.empty());
    when(paymentRepository.createIfAbsent(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    paymentInitTask.execute(context);

    assertEquals(PaymentStatus.CREATED, context.getPayment().getStatus());
    assertFalse(context.isWorkflowCompleted());
  }

  private ProcessPaymentContext context() {
    return new ProcessPaymentContext(new ProcessPaymentRequest()
        .client(com.checkout.payment.gateway.model.ClientEnum.EBAY)
        .requestKey("request-key")
        .cardNumber("2222405343248877")
        .expiryMonth(12)
        .expiryYear(2099)
        .currency("GBP")
        .amount(100)
        .cvv("123"));
  }

  private Payment payment(PaymentStatus status) {
    return new Payment(
        UUID.randomUUID(),
        ClientEnum.EBAY,
        "request-key",
        status,
        "8877",
        12,
        2099,
        "GBP",
        100);
  }
}
