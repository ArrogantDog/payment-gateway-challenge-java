package com.checkout.payment.gateway.helper;

import com.checkout.payment.gateway.model.es.ExceptionDocument;
import com.checkout.payment.gateway.model.es.ExceptionDocument.ExceptionCase;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class ESHelper {

  public static final String PAYMENT_GATEWAY_EXCEPTION_INDEX =
      "PAYMENT_GATEWAY_EXCEPTION";

  private final List<ExceptionDocument> documents =
      new CopyOnWriteArrayList<>();

  public void recordBankInvokeRetryExhausted(
      UUID paymentId,
      String message) {
    ExceptionDocument document =
        new ExceptionDocument();
    document.setPaymentId(paymentId);
    document.setExceptionCase(ExceptionCase.BANK_INVOKE_RETRY_EXHAUSTED);
    document.setMessage(message);
    document.setCreationDate(new Date());
    documents.add(document);
  }

  public List<ExceptionDocument> findAll() {
    return new ArrayList<>(documents);
  }

  public void clear() {
    documents.clear();
  }
}
