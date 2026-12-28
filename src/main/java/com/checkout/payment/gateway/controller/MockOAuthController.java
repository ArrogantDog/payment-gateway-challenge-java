package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.model.token.TokenRequest;
import com.checkout.payment.gateway.model.token.TokenResponse;
import com.checkout.payment.gateway.service.MockOAuthTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/oauth")
public class MockOAuthController {
  @Autowired
  private MockOAuthTokenService tokenService;

  @PostMapping("/token")
  public ResponseEntity<TokenResponse> issueToken(@RequestBody TokenRequest request) {
    return ResponseEntity.ok(
        tokenService.issueToken(request.getClientId(), request.getClientSecret()));
  }
}
