package com.checkout.payment.gateway.helper;

import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.model.event.PaymentStatusUpdateEvent;
import com.checkout.payment.gateway.repository.OutboxRepository;
import com.checkout.payment.gateway.repository.PaymentRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DBHelper {

  private final PaymentRepository paymentRepository;
  private final OutboxRepository outboxRepository;

  public DBHelper(
      PaymentRepository paymentRepository,
      OutboxRepository outboxRepository) {
    this.paymentRepository = paymentRepository;
    this.outboxRepository = outboxRepository;
  }

  @Transactional
  public Payment updatePaymentAndInsertOutbox(
      Payment payment,
      PaymentStatusUpdateEvent event) {
    validateEvent(payment, event);

    Payment savedPayment = paymentRepository.update(payment);
    outboxRepository.save(event);
    return savedPayment;
  }

  private void validateEvent(
      Payment payment,
      PaymentStatusUpdateEvent event) {
    if (event == null
        || !payment.getId().equals(event.getPaymentId())
        || payment.getStatus() != event.getStatus()) {
      throw new IllegalArgumentException(
          "Payment and payment status event must describe the same state");
    }
  }
}
