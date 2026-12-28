package com.checkout.payment.gateway.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class HttpBankClient implements BankClient {
  @Autowired
  @Qualifier("bankRestTemplate")
  private RestTemplate restTemplate;

  @Value("${bank.base-url}")
  private String bankBaseUrl;

  @Override
  public ResponseEntity<BankAuthResponse> authorize(BankAuthRequest request) {
    return restTemplate.postForEntity(
        bankBaseUrl + "/payments",
        request,
        BankAuthResponse.class);
  }
}
