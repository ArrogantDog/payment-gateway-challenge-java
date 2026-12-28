package com.checkout.payment.gateway.workflow.context;

import com.checkout.payment.gateway.domain.Payment;
import java.util.UUID;

public class GetPaymentContext {
  private final UUID paymentId;
  private Payment payment;

  public GetPaymentContext(UUID paymentId) {
    this.paymentId = paymentId;
  }

  public UUID getPaymentId() {
    return paymentId;
  }

  public Payment getPayment() {
    return payment;
  }

  public void setPayment(Payment payment) {
    this.payment = payment;
  }
}
