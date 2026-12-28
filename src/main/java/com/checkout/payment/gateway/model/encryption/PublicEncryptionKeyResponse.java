package com.checkout.payment.gateway.model.encryption;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PublicEncryptionKeyResponse {
  private String keyId;
  private String algorithm;
  private String encryptionMethod;
  private String publicKey;
}
