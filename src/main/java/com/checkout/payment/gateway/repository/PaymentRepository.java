package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.enums.ClientEnum;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
  Optional<Payment> findByClientAndRequestKey(ClientEnum client, String requestKey)
      throws PaymentGatewayException;

  Optional<Payment> findById(UUID paymentId) throws PaymentGatewayException;

  Payment createIfAbsent(Payment payment) throws PaymentGatewayException;

  Payment update(Payment payment) throws PaymentGatewayException;
}
