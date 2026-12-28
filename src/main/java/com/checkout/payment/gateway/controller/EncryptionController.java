package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.encryption.EncryptionKeyProvider;
import com.checkout.payment.gateway.model.encryption.PublicEncryptionKeyResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/encryption/keys")
public class EncryptionController {

  private final EncryptionKeyProvider keyProvider;

  public EncryptionController(EncryptionKeyProvider keyProvider) {
    this.keyProvider = keyProvider;
  }

  @GetMapping("/current")
  public PublicEncryptionKeyResponse getCurrentKey() {
    String keyId = EncryptionKeyProvider.CURRENT_KEY_ID;
    String publicKey = toPem(keyProvider.getPublicKey(keyId).getEncoded());
    return new PublicEncryptionKeyResponse(
        keyId,
        "RSA-OAEP-256",
        "A256GCM",
        publicKey);
  }

  private String toPem(byte[] encodedKey) {
    String encoded = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8))
        .encodeToString(encodedKey);
    return "-----BEGIN PUBLIC KEY-----\n"
        + encoded
        + "\n-----END PUBLIC KEY-----";
  }
}
