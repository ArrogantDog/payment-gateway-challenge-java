package com.checkout.payment.gateway.workflow;

public enum WorkflowType {
  PROCESS_PAYMENT("process-payment"),
  GET_PAYMENT("get-payment");

  private final String value;

  WorkflowType(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }
}
