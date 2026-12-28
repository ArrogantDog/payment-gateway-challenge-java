package com.checkout.payment.gateway.workflow;

public interface WorkflowTask<C> {
  void execute(C context);
}
