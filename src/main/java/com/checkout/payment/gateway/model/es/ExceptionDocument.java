package com.checkout.payment.gateway.model.es;

import java.util.Date;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExceptionDocument {

  private UUID paymentId;
  private ExceptionCase exceptionCase;
  private String message;
  private Date creationDate;

  public enum ExceptionCase {
    BANK_INVOKE_RETRY_EXHAUSTED
  }
}
