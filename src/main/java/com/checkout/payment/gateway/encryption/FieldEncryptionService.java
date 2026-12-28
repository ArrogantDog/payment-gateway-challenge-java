package com.checkout.payment.gateway.encryption;

import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jose.crypto.RSAEncrypter;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;
import org.springframework.stereotype.Service;

@Service
public class FieldEncryptionService {

  private static final JWEAlgorithm ALGORITHM = JWEAlgorithm.RSA_OAEP_256;
  private static final EncryptionMethod ENCRYPTION_METHOD = EncryptionMethod.A256GCM;

  private final EncryptionKeyProvider keyProvider;

  public FieldEncryptionService(EncryptionKeyProvider keyProvider) {
    this.keyProvider = keyProvider;
  }

  public String encrypt(String value, String keyId) {
    PublicKey publicKey = keyProvider.getPublicKey(keyId);
    if (!(publicKey instanceof RSAPublicKey rsaPublicKey)) {
      throw invalidEncryption("Unknown encryption key ID");
    }

    try {
      JWEHeader header = new JWEHeader.Builder(ALGORITHM, ENCRYPTION_METHOD)
          .keyID(keyId)
          .build();
      JWEObject jweObject = new JWEObject(header, new Payload(value));
      jweObject.encrypt(new RSAEncrypter(rsaPublicKey));
      return jweObject.serialize();
    } catch (JOSEException exception) {
      throw new PaymentGatewayException(
          PaymentGatewayError.INTERNAL_SERVER_ERROR,
          "Failed to encrypt sensitive payment data",
          exception);
    }
  }

  public String decrypt(String token, String requestKeyId) {
    PrivateKey privateKey = keyProvider.getPrivateKey(requestKeyId);
    if (!(privateKey instanceof RSAPrivateKey rsaPrivateKey)) {
      throw invalidEncryption("Unknown encryption key ID");
    }

    try {
      JWEObject jweObject = JWEObject.parse(token);
      validateProtectedHeader(jweObject.getHeader(), requestKeyId);
      jweObject.decrypt(new RSADecrypter(rsaPrivateKey));
      return jweObject.getPayload().toString();
    } catch (ParseException | JOSEException exception) {
      throw new PaymentGatewayException(
          PaymentGatewayError.VALIDATION_ERROR,
          "Sensitive payment data could not be decrypted",
          exception);
    }
  }

  private void validateProtectedHeader(JWEHeader header, String requestKeyId) {
    if (!ALGORITHM.equals(header.getAlgorithm())) {
      throw invalidEncryption("JWE alg must be RSA-OAEP-256");
    }
    if (!ENCRYPTION_METHOD.equals(header.getEncryptionMethod())) {
      throw invalidEncryption("JWE enc must be A256GCM");
    }
    if (!requestKeyId.equals(header.getKeyID())) {
      throw invalidEncryption("JWE kid must match the Encryption-Key-Id header");
    }
  }

  private PaymentGatewayException invalidEncryption(String message) {
    return new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR, message);
  }
}
