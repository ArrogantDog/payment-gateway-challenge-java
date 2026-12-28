package com.checkout.payment.gateway.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.client.BankAuthResponse;
import com.checkout.payment.gateway.client.BankClient;
import com.checkout.payment.gateway.encryption.EncryptionKeyProvider;
import com.checkout.payment.gateway.encryption.FieldEncryptionService;
import com.checkout.payment.gateway.repository.InMemoryPaymentRepository;
import com.checkout.payment.gateway.service.MockOAuthTokenService;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.client.ResourceAccessException;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayControllerTest {
  @Autowired
  private MockMvc mvc;

  @Autowired
  private InMemoryPaymentRepository paymentRepository;

  @Autowired
  private MockOAuthTokenService tokenService;

  @Autowired
  private FieldEncryptionService encryptionService;

  @MockBean
  private BankClient bankClient;

  private String authorization;

  @BeforeEach
  void authenticateClient() {
    authorization = "Bearer "
        + tokenService.issueToken("ebay-app", "ebay-secret").getAccessToken();
  }

  @AfterEach
  void cleanUp() {
    paymentRepository.clear();
  }

  @Test
  void authorizedPaymentCanBeCreatedAndRetrieved() throws Exception {
    when(bankClient.authorize(any())).thenReturn(ResponseEntity.ok(
        new BankAuthResponse(true, "auth-code")));

    MvcResult result = mvc.perform(paymentPost(authorization)
            .content(validRequest("2222405343248877")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andExpect(jsonPath("$.cardNumberLastFour").value("8877"))
        .andReturn();

    String body = result.getResponse().getContentAsString();
    String paymentId = body.substring(
        body.indexOf("\"id\":\"") + 6,
        body.indexOf("\"", body.indexOf("\"id\":\"") + 6));

    mvc.perform(get("/payment_gateway/payment/" + paymentId)
            .header("Authorization", authorization))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andExpect(jsonPath("$.cardNumberLastFour").value("8877"));
  }

  @Test
  void declinedPaymentIsStored() throws Exception {
    when(bankClient.authorize(any())).thenReturn(ResponseEntity.ok(
        new BankAuthResponse(false, "")));

    mvc.perform(paymentPost(authorization)
            .content(validRequest("2222405343248878")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Declined"));
  }

  @Test
  void invalidPaymentIsRejectedBeforeCallingBank() throws Exception {
    mvc.perform(paymentPost(authorization)
            .content(validRequest("123")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.errorId").value("400"));

    verify(bankClient, never()).authorize(any());
  }

  @Test
  void bankTimeoutReturnsGatewayTimeout() throws Exception {
    when(bankClient.authorize(any())).thenThrow(
        new ResourceAccessException("timed out"));

    mvc.perform(paymentPost(authorization)
            .content(validRequest("2222405343248877")))
        .andExpect(status().isGatewayTimeout())
        .andExpect(jsonPath("$.error.errorId").value("520"));
  }

  @Test
  void bankServerErrorReturnsBadGateway() throws Exception {
    when(bankClient.authorize(any())).thenReturn(
        ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(null));

    mvc.perform(paymentPost(authorization)
            .content(validRequest("2222405343248877")))
        .andExpect(status().isBadGateway())
        .andExpect(jsonPath("$.error.errorId").value("521"));
  }

  @Test
  void missingPaymentReturnsNotFound() throws Exception {
    mvc.perform(get("/payment_gateway/payment/78e8628c-c4e8-4b92-9f05-dc200fa46f8f")
            .header("Authorization", authorization))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.errorId").value("410"));
  }

  @Test
  void repeatedRequestReturnsStoredPaymentWithoutCallingBankAgain() throws Exception {
    when(bankClient.authorize(any())).thenReturn(ResponseEntity.ok(
        new BankAuthResponse(true, "auth-code")));
    String request = validRequest("2222405343248877");

    MvcResult firstResult = mvc.perform(paymentPost(authorization)
            .content(request))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andReturn();

    MvcResult secondResult = mvc.perform(paymentPost(authorization)
            .content(request))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andReturn();

    assertEquals(
        firstResult.getResponse().getContentAsString(),
        secondResult.getResponse().getContentAsString());
    verify(bankClient, times(1)).authorize(any());
  }

  @Test
  void differentClientsCanUseTheSameRequestKey() throws Exception {
    when(bankClient.authorize(any())).thenReturn(ResponseEntity.ok(
        new BankAuthResponse(true, "auth-code")));
    String requestKey = UUID.randomUUID().toString();
    String amazonAuthorization = "Bearer "
        + tokenService.issueToken("amazon-app", "amazon-secret").getAccessToken();

    mvc.perform(paymentPost(authorization)
            .content(validRequest("ebay", requestKey, "2222405343248877")))
        .andExpect(status().isOk());

    mvc.perform(paymentPost(amazonAuthorization)
            .content(validRequest("amazon", requestKey, "2222405343248877")))
        .andExpect(status().isOk());

    verify(bankClient, times(2)).authorize(any());
  }

  @Test
  void nonIsoCurrencyIsRejectedBeforeCallingBank() throws Exception {
    String request = validRequest("2222405343248877")
        .replace("\"currency\": \"GBP\"", "\"currency\": \"ABC\"");

    mvc.perform(paymentPost(authorization)
            .content(request))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.errorId").value("400"));

    verify(bankClient, never()).authorize(any());
  }

  @Test
  void missingBearerTokenIsRejectedByFilter() throws Exception {
    mvc.perform(post("/payment_gateway/payment")
            .contentType("application/json")
            .content(validRequest("2222405343248877")))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.error.errorId").value("401"));

    verify(bankClient, never()).authorize(any());
  }

  @Test
  void mockOAuthEndpointIssuesBearerToken() throws Exception {
    mvc.perform(post("/oauth/token")
            .contentType("application/json")
            .content("""
                {
                  "clientId": "apple-app",
                  "clientSecret": "apple-secret"
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").isNotEmpty())
        .andExpect(jsonPath("$.tokenType").value("Bearer"))
        .andExpect(jsonPath("$.expiresIn").value(43200));
  }

  @Test
  void authenticatedClientOutsideWhitelistIsRejectedByFilter() throws Exception {
    String walmartAuthorization = "Bearer "
        + tokenService.issueToken("walmart-app", "walmart-secret").getAccessToken();

    mvc.perform(post("/payment_gateway/payment")
            .header("Authorization", walmartAuthorization)
            .contentType("application/json")
            .content(validRequest("2222405343248877")))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error.errorId").value("403"));

    verify(bankClient, never()).authorize(any());
  }

  @Test
  void oauthApplicationAndBusinessClientAreIndependent() throws Exception {
    when(bankClient.authorize(any())).thenReturn(ResponseEntity.ok(
        new BankAuthResponse(true, "auth-code")));

    mvc.perform(paymentPost(authorization)
            .content(validRequest(
                "amazon", UUID.randomUUID().toString(), "2222405343248877")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"));

    verify(bankClient, times(1)).authorize(any());
  }

  @Test
  void anyAuthenticatedWhitelistedApplicationCanRetrievePaymentById() throws Exception {
    when(bankClient.authorize(any())).thenReturn(ResponseEntity.ok(
        new BankAuthResponse(true, "auth-code")));
    MvcResult result = mvc.perform(paymentPost(authorization)
            .content(validRequest("2222405343248877")))
        .andExpect(status().isOk())
        .andReturn();
    String body = result.getResponse().getContentAsString();
    String paymentId = body.substring(
        body.indexOf("\"id\":\"") + 6,
        body.indexOf("\"", body.indexOf("\"id\":\"") + 6));
    String amazonAuthorization = "Bearer "
        + tokenService.issueToken("amazon-app", "amazon-secret").getAccessToken();

    mvc.perform(get("/payment_gateway/payment/" + paymentId)
            .header("Authorization", amazonAuthorization))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("Authorized"));
  }

  private String validRequest(String cardNumber) {
    return validRequest(UUID.randomUUID().toString(), cardNumber);
  }

  private String validRequest(String requestKey, String cardNumber) {
    return validRequest("ebay", requestKey, cardNumber);
  }

  private String validRequest(String client, String requestKey, String cardNumber) {
    String keyId = EncryptionKeyProvider.CURRENT_KEY_ID;
    String encryptedCardNumber = encryptionService.encrypt(cardNumber, keyId);
    String encryptedCvv = encryptionService.encrypt("123", keyId);
    return """
        {
          "client": "%s",
          "requestKey": "%s",
          "cardNumber": "%s",
          "expiryMonth": 12,
          "expiryYear": 2099,
          "currency": "GBP",
          "amount": 100,
          "cvv": "%s"
        }
        """.formatted(client.toUpperCase(), requestKey, encryptedCardNumber, encryptedCvv);
  }

  private MockHttpServletRequestBuilder paymentPost(String bearerToken) {
    return post("/payment_gateway/payment")
        .header("Authorization", bearerToken)
        .header("Encryption-Key-Id", EncryptionKeyProvider.CURRENT_KEY_ID)
        .header("Encrypted-Propertyies", "cardNumber,cvv")
        .contentType("application/json");
  }
}
