package com.checkout.payment.gateway.exception;

import java.util.Objects;

public class PaymentGatewayException extends RuntimeException {
  private final PaymentGatewayError error;

  public PaymentGatewayException(PaymentGatewayError error) {
    this(error, error.getDefaultMessage(), null);
  }

  public PaymentGatewayException(PaymentGatewayError error, String message) {
    this(error, message, null);
  }

  public PaymentGatewayException(PaymentGatewayError error, Throwable cause) {
    this(error, error.getDefaultMessage(), cause);
  }

  public PaymentGatewayException(
      PaymentGatewayError error,
      String message,
      Throwable cause) {
    super(message, cause);
    this.error = Objects.requireNonNull(error, "PaymentGatewayError is required");
  }

  public PaymentGatewayError getError() {
    return error;
  }
}
