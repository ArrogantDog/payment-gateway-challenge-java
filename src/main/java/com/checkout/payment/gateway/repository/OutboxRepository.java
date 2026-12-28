package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.model.event.PaymentStatusUpdateEvent;
import com.checkout.payment.gateway.exception.PaymentGatewayException;

public interface OutboxRepository {
  void save(PaymentStatusUpdateEvent event) throws PaymentGatewayException;
}
