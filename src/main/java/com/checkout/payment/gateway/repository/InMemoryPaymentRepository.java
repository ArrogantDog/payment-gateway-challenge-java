package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.enums.ClientEnum;
import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryPaymentRepository implements PaymentRepository {

  private final Map<UUID, Payment> payments = new ConcurrentHashMap<>();
  private final Map<IdempotencyKey, UUID> paymentIdsByIdempotencyKey =
      new ConcurrentHashMap<>();

  @Override
  public Optional<Payment> findByClientAndRequestKey(ClientEnum client, String requestKey) {
    try {
      UUID paymentId = paymentIdsByIdempotencyKey.get(new IdempotencyKey(client, requestKey));
      return paymentId == null ? Optional.empty() : Optional.ofNullable(payments.get(paymentId));
    } catch (Exception exception) {
      throw new PaymentGatewayException(PaymentGatewayError.DB_OPERATION_FAILED_ERROR,
          "Failed to find payment by client and request key", exception);
    }
  }

  @Override
  public synchronized Payment createIfAbsent(Payment payment) {
    try {
      IdempotencyKey idempotencyKey = new IdempotencyKey(
          payment.getClient(), payment.getRequestKey());
      UUID existingPaymentId = paymentIdsByIdempotencyKey.get(idempotencyKey);

      if (existingPaymentId != null) {
        return payments.get(existingPaymentId);
      }

      payments.put(payment.getId(), payment);
      paymentIdsByIdempotencyKey.put(idempotencyKey, payment.getId());
      return payment;
    } catch (Exception exception) {
      throw new PaymentGatewayException(PaymentGatewayError.DB_OPERATION_FAILED_ERROR,
          "Failed to create payment", exception);
    }
  }

  @Override
  public Payment update(Payment payment) {
    Payment updatedPayment;
    try {
      updatedPayment = payments.computeIfPresent(payment.getId(), (id, existingPayment) -> payment);
    } catch (Exception exception) {
      throw new PaymentGatewayException(PaymentGatewayError.DB_OPERATION_FAILED_ERROR,
          "Failed to update payment", exception);
    }

    if (updatedPayment == null) {
      throw new PaymentGatewayException(PaymentGatewayError.DB_NOT_FOUND_ERROR,
          "Payment not found: " + payment.getId());
    }
    return updatedPayment;
  }

  @Override
  public Optional<Payment> findById(UUID paymentId) {
    try {
      return Optional.ofNullable(payments.get(paymentId));
    } catch (RuntimeException exception) {
      throw new PaymentGatewayException(PaymentGatewayError.DB_OPERATION_FAILED_ERROR,
          "Failed to find payment by ID", exception);
    }
  }

  public void clear() {
    payments.clear();
    paymentIdsByIdempotencyKey.clear();
  }

  private static final class IdempotencyKey {

    private final ClientEnum client;
    private final String requestKey;

    private IdempotencyKey(ClientEnum client, String requestKey) {
      this.client = client;
      this.requestKey = requestKey;
    }

    @Override
    public boolean equals(Object other) {
      if (this == other) {
        return true;
      }
      if (!(other instanceof IdempotencyKey that)) {
        return false;
      }
      return client.equals(that.client) && requestKey.equals(that.requestKey);
    }

    @Override
    public int hashCode() {
      return Objects.hash(client, requestKey);
    }
  }
}
