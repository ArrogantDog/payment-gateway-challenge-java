package com.checkout.payment.gateway.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BankAuthResponse {
  private Boolean authorized;

  @JsonProperty("authorization_code")
  private String authorizationCode;

  public BankAuthResponse() {
  }

  public BankAuthResponse(Boolean authorized, String authorizationCode) {
    this.authorized = authorized;
    this.authorizationCode = authorizationCode;
  }

  public Boolean getAuthorized() {
    return authorized;
  }

  public void setAuthorized(Boolean authorized) {
    this.authorized = authorized;
  }

  public String getAuthorizationCode() {
    return authorizationCode;
  }

  public void setAuthorizationCode(String authorizationCode) {
    this.authorizationCode = authorizationCode;
  }
}
