package com.checkout.payment.gateway.exception;

import com.checkout.payment.gateway.model.ErrorResponse;
import com.checkout.payment.gateway.model.ErrorDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class CommonExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(CommonExceptionHandler.class);

  @ExceptionHandler(PaymentGatewayException.class)
  public ResponseEntity<ErrorResponse> handlePaymentGatewayException(
      PaymentGatewayException exception) {
    PaymentGatewayError error = exception.getError();
    LOG.error("Payment gateway error: code={}", error.getCode(), exception);
    return ResponseEntity
        .status(error.getHttpStatus())
        .body(errorResponse(error, exception.getMessage()));
  }

  @ExceptionHandler({
      HttpMessageNotReadableException.class,
      MethodArgumentNotValidException.class,
      MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<ErrorResponse> handleInvalidRequest(Exception exception) {
    PaymentGatewayError error = PaymentGatewayError.VALIDATION_ERROR;
    LOG.warn("Invalid request", exception);
    return ResponseEntity
        .status(error.getHttpStatus())
        .body(errorResponse(error, error.getDefaultMessage()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception) {
    PaymentGatewayError error = PaymentGatewayError.INTERNAL_SERVER_ERROR;
    LOG.error("Unexpected payment gateway error", exception);
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(errorResponse(error, error.getDefaultMessage()));
  }

  private ErrorResponse errorResponse(PaymentGatewayError error, String message) {
    return new ErrorResponse()
        .error(new ErrorDetail()
            .errorId(String.valueOf(error.getCode()))
            .errorName(error.name())
            .domain("PAYMENT_GATEWAY")
            .message(message));
  }
}
