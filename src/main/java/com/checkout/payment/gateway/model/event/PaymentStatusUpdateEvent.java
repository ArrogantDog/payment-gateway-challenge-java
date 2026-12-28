package com.checkout.payment.gateway.model.event;

import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.enums.ClientEnum;
import com.checkout.payment.gateway.enums.PaymentStatus;
import java.util.Date;
import java.util.UUID;
import lombok.Getter;

@Getter
public class PaymentStatusUpdateEvent {

  public static final String EVENT_NAME = "PAYMENT.STATUS.UPDATE";

  private final UUID eventId;
  private final String eventName;
  private final Date creationDate;
  private final UUID paymentId;
  private final ClientEnum client;
  private final PaymentStatus status;
  private final String currency;
  private final int amount;

  private PaymentStatusUpdateEvent(
      UUID eventId,
      String eventName,
      Date creationDate,
      UUID paymentId,
      ClientEnum client,
      PaymentStatus status,
      String currency,
      int amount) {
    this.eventId = eventId;
    this.eventName = eventName;
    this.creationDate = creationDate;
    this.paymentId = paymentId;
    this.client = client;
    this.status = status;
    this.currency = currency;
    this.amount = amount;
  }

  public static PaymentStatusUpdateEvent from(Payment payment) {
    return new PaymentStatusUpdateEvent(
        UUID.randomUUID(),
        EVENT_NAME,
        new Date(),
        payment.getId(),
        payment.getClient(),
        payment.getStatus(),
        payment.getCurrency(),
        payment.getAmount());
  }
}
