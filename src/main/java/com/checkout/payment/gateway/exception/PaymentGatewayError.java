package com.checkout.payment.gateway.exception;

import org.springframework.http.HttpStatus;

public enum PaymentGatewayError {
  // Common gateway errors
  VALIDATION_ERROR(400, HttpStatus.BAD_REQUEST, "Payment request is invalid"),
  AUTHENTICATION_ERROR(401, HttpStatus.UNAUTHORIZED, "Client authentication failed"),
  CLIENT_NOT_ALLOWED_ERROR(403, HttpStatus.FORBIDDEN, "Client is not allowed"),
  INTERNAL_SERVER_ERROR(500, HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred"),
  RETRY_EXHAUSTED_ERROR(501, HttpStatus.INTERNAL_SERVER_ERROR, "Retry attempts were exhausted"),

  // Payment storage errors
  DB_NOT_FOUND_ERROR(410, HttpStatus.NOT_FOUND, "No payment is found in DB"),
  DB_OPERATION_FAILED_ERROR(510, HttpStatus.INTERNAL_SERVER_ERROR, "Database operation failed"),

  // Bank client errors
  BANK_TIMEOUT_ERROR(520, HttpStatus.GATEWAY_TIMEOUT, "Bank request timed out"),
  BANK_INTERNAL_SERVER_ERROR(521, HttpStatus.BAD_GATEWAY, "Bank internal server error"),
  BANK_INVALID_RESPONSE_ERROR(420, HttpStatus.BAD_REQUEST, "Bank returned an invalid response");

  private final int code;
  private final HttpStatus httpStatus;
  private final String defaultMessage;

  PaymentGatewayError(int code, HttpStatus httpStatus, String defaultMessage) {
    this.code = code;
    this.httpStatus = httpStatus;
    this.defaultMessage = defaultMessage;
  }

  public int getCode() {
    return code;
  }

  public HttpStatus getHttpStatus() {
    return httpStatus;
  }

  public String getDefaultMessage() {
    return defaultMessage;
  }
}
