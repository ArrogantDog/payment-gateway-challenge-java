package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.model.PaymentResponse;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.workflow.Workflow;
import com.checkout.payment.gateway.workflow.WorkflowExecutor;
import com.checkout.payment.gateway.workflow.context.GetPaymentContext;
import com.checkout.payment.gateway.workflow.context.ProcessPaymentContext;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {
  @Autowired
  private WorkflowExecutor workflowExecutor;

  @Autowired
  @Qualifier("processPaymentWorkflow")
  private Workflow<ProcessPaymentContext> processPaymentWorkflow;

  @Autowired
  @Qualifier("getPaymentWorkflow")
  private Workflow<GetPaymentContext> getPaymentWorkflow;

  @Override
  public PaymentResponse processPayment(ProcessPaymentRequest request) {
    ProcessPaymentContext context = new ProcessPaymentContext(request);
    workflowExecutor.execute(processPaymentWorkflow, context);
    return toResponse(context.getPayment());
  }

  @Override
  public PaymentResponse getPayment(UUID paymentId) {
    GetPaymentContext context = new GetPaymentContext(paymentId);
    workflowExecutor.execute(getPaymentWorkflow, context);
    return toResponse(context.getPayment());
  }

  private PaymentResponse toResponse(Payment payment) {
    return new PaymentResponse()
        .id(payment.getId())
        .status(PaymentResponse.StatusEnum.fromValue(payment.getStatus().getName()))
        .cardNumberLastFour(payment.getCardNumberLastFour())
        .expiryMonth(payment.getExpiryMonth())
        .expiryYear(payment.getExpiryYear())
        .currency(payment.getCurrency())
        .amount(payment.getAmount());
  }
}
