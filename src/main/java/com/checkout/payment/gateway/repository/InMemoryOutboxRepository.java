package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.checkout.payment.gateway.model.event.PaymentStatusUpdateEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryOutboxRepository implements OutboxRepository {

  private final List<PaymentStatusUpdateEvent> events = new CopyOnWriteArrayList<>();

  @Override
  public void save(PaymentStatusUpdateEvent event) {
    try {
      events.add(event);
    } catch (Exception exception) {
      throw new PaymentGatewayException(PaymentGatewayError.DB_OPERATION_FAILED_ERROR,
          "Failed to save payment status event", exception);
    }
  }

  public List<PaymentStatusUpdateEvent> findAll() {
    return new ArrayList<>(events);
  }

  public void clear() {
    events.clear();
  }
}
