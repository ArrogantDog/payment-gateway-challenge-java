package com.checkout.payment.gateway.workflow.context;

import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import com.checkout.payment.gateway.workflow.WorkflowContext;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessPaymentContext implements WorkflowContext {

  private ProcessPaymentRequest request;
  private Payment payment;
  private boolean workflowCompleted;

  public ProcessPaymentContext(ProcessPaymentRequest request) {
    this.request = request;
  }

  @Override
  public boolean isWorkflowCompleted() {
    return workflowCompleted;
  }

  public void completeWorkflow() {
    this.workflowCompleted = true;
  }
}
