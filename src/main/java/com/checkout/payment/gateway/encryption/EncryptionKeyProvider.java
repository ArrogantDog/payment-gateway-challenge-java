package com.checkout.payment.gateway.encryption;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class EncryptionKeyProvider {

  public static final String CURRENT_KEY_ID = "encryption-key-v1";

  private final Map<String, KeyPair> keys;

  public EncryptionKeyProvider() {
    keys = Map.of(CURRENT_KEY_ID, generateKeyPair());
  }

  public PublicKey getPublicKey(String keyId) {
    KeyPair keyPair = keys.get(keyId);
    return keyPair == null ? null : keyPair.getPublic();
  }

  public PrivateKey getPrivateKey(String keyId) {
    KeyPair keyPair = keys.get(keyId);
    return keyPair == null ? null : keyPair.getPrivate();
  }

  private KeyPair generateKeyPair() {
    try {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
      generator.initialize(2048);
      return generator.generateKeyPair();
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("RSA encryption is not available", exception);
    }
  }
}
