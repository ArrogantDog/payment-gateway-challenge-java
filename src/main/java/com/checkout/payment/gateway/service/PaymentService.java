package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.model.PaymentResponse;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import java.util.UUID;

public interface PaymentService {
  PaymentResponse processPayment(ProcessPaymentRequest request);

  PaymentResponse getPayment(UUID paymentId);
}
