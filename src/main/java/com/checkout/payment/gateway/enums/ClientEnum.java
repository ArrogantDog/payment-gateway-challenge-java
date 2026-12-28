package com.checkout.payment.gateway.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

public enum ClientEnum {
  EBAY("ebay"),
  AMAZON("amazon"),
  APPLE("apple");

  private final String value;

  ClientEnum(String value) {
    this.value = value;
  }

  @JsonValue
  public String getValue() {
    return value;
  }

  @JsonCreator
  public static ClientEnum fromValue(String value) {
    return Arrays.stream(values())
        .filter(client -> client.value.equalsIgnoreCase(value))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown client: " + value));
  }
}
