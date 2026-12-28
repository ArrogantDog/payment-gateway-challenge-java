package com.checkout.payment.gateway.domain;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.enums.ClientEnum;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Payment {
  private final UUID id;
  private final ClientEnum client;
  private final String requestKey;
  private final PaymentStatus status;
  private final String cardNumberLastFour;
  private final int expiryMonth;
  private final int expiryYear;
  private final String currency;
  private final int amount;

  public Payment withStatus(PaymentStatus newStatus) {
    return new Payment(
        id,
        client,
        requestKey,
        newStatus,
        cardNumberLastFour,
        expiryMonth,
        expiryYear,
        currency,
        amount);
  }
}
