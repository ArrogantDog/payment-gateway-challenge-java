package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.checkout.payment.gateway.model.token.TokenResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class MockOAuthTokenService {

  private static final Duration TOKEN_TTL = Duration.ofHours(12);
  private static final Map<String, String> MOCK_APPLICATIONS = Map.of(
      "ebay-app", "ebay-secret",
      "amazon-app", "amazon-secret",
      "apple-app", "apple-secret",
      "walmart-app", "walmart-secret");

  private final Map<String, TokenDetails> tokens = new ConcurrentHashMap<>();

  public TokenResponse issueToken(String clientIdValue, String clientSecret) {
    if (clientIdValue == null
        || clientSecret == null
        || !clientSecret.equals(MOCK_APPLICATIONS.get(clientIdValue))) {
      throw invalidCredentials();
    }

    String accessToken = UUID.randomUUID().toString();
    tokens.put(accessToken, new TokenDetails(clientIdValue, Instant.now().plus(TOKEN_TTL)));
    return new TokenResponse(accessToken, "Bearer", TOKEN_TTL.toSeconds());
  }

  public String authenticate(String authorizationHeader) {
    if (authorizationHeader == null
        || !authorizationHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
      throw new PaymentGatewayException(
          PaymentGatewayError.AUTHENTICATION_ERROR,
          "A Bearer token is required");
    }

    String accessToken = authorizationHeader.substring(7).trim();
    TokenDetails tokenDetails = tokens.get(accessToken);
    if (tokenDetails == null || !tokenDetails.expiresAt.isAfter(Instant.now())) {
      tokens.remove(accessToken);
      throw new PaymentGatewayException(
          PaymentGatewayError.AUTHENTICATION_ERROR,
          "Bearer token is invalid or expired");
    }

    return tokenDetails.applicationId;
  }

  private PaymentGatewayException invalidCredentials() {
    return new PaymentGatewayException(
        PaymentGatewayError.AUTHENTICATION_ERROR,
        "Invalid OAuth client credentials");
  }

  private static final class TokenDetails {

    private final String applicationId;
    private final Instant expiresAt;

    private TokenDetails(String applicationId, Instant expiresAt) {
      this.applicationId = applicationId;
      this.expiresAt = expiresAt;
    }
  }
}
