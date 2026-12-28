package com.checkout.payment.gateway.encryption;

import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

@ControllerAdvice
public class EncryptionAdvice extends RequestBodyAdviceAdapter {

  private static final String ENCRYPTION_KEY_ID_HEADER = "Encryption-Key-Id";
  private static final String ENCRYPTED_PROPERTIES_HEADER = "Encrypted-Propertyies";
  private static final Set<String> REQUIRED_PROPERTIES = Set.of("cardNumber", "cvv");

  private final FieldEncryptionService encryptionService;

  public EncryptionAdvice(FieldEncryptionService encryptionService) {
    this.encryptionService = encryptionService;
  }

  @Override
  public boolean supports(
      MethodParameter methodParameter,
      Type targetType,
      Class<? extends HttpMessageConverter<?>> converterType) {
    return ProcessPaymentRequest.class.equals(targetType);
  }

  @Override
  public Object afterBodyRead(
      Object body,
      HttpInputMessage inputMessage,
      MethodParameter parameter,
      Type targetType,
      Class<? extends HttpMessageConverter<?>> converterType) {
    ProcessPaymentRequest request = (ProcessPaymentRequest) body;
    String keyId = inputMessage.getHeaders().getFirst(ENCRYPTION_KEY_ID_HEADER);
    String encryptedPropertiesHeader = inputMessage.getHeaders()
        .getFirst(ENCRYPTED_PROPERTIES_HEADER);

    if (StringUtils.isBlank(keyId) || StringUtils.isBlank(encryptedPropertiesHeader)) {
      throw invalidEncryption(
          "Encryption-Key-Id and Encrypted-Propertyies headers are required");
    }

    Set<String> encryptedProperties = Arrays.stream(encryptedPropertiesHeader.split(","))
        .map(String::trim)
        .filter(StringUtils::isNotBlank)
        .collect(Collectors.toSet());
    if (!encryptedProperties.equals(REQUIRED_PROPERTIES)) {
      throw invalidEncryption(
          "Encrypted-Propertyies must contain cardNumber and cvv");
    }

    request.setCardNumber(encryptionService.decrypt(request.getCardNumber(), keyId));
    request.setCvv(encryptionService.decrypt(request.getCvv(), keyId));
    return request;
  }

  private PaymentGatewayException invalidEncryption(String message) {
    return new PaymentGatewayException(PaymentGatewayError.VALIDATION_ERROR, message);
  }
}
