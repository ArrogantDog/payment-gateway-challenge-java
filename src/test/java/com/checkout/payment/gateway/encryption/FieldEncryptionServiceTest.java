package com.checkout.payment.gateway.encryption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FieldEncryptionServiceTest {

  private FieldEncryptionService encryptionService;

  @BeforeEach
  void setUp() {
    encryptionService = new FieldEncryptionService(new EncryptionKeyProvider());
  }

  @Test
  void encryptsAndDecryptsWithCheckoutSupportedAlgorithms() {
    String keyId = EncryptionKeyProvider.CURRENT_KEY_ID;
    String token = encryptionService.encrypt("2222405343248877", keyId);

    assertEquals("2222405343248877", encryptionService.decrypt(token, keyId));
  }

  @Test
  void rejectsUnknownKeyId() {
    PaymentGatewayException exception = assertThrows(
        PaymentGatewayException.class,
        () -> encryptionService.decrypt("not-a-jwe", "unknown-key"));

    assertEquals(PaymentGatewayError.VALIDATION_ERROR, exception.getError());
  }
}
