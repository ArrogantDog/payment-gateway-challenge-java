package com.checkout.payment.gateway.model.token;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class TokenRequest {
  private String clientId;
  private String clientSecret;

}
