package com.checkout.payment.gateway.client;

import org.springframework.http.ResponseEntity;

public interface BankClient {
  ResponseEntity<BankAuthResponse> authorize(BankAuthRequest request);
}
