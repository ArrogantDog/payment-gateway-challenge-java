package com.checkout.payment.gateway.workflow;

import com.checkout.payment.gateway.workflow.context.GetPaymentContext;
import com.checkout.payment.gateway.workflow.context.ProcessPaymentContext;
import com.checkout.payment.gateway.workflow.task.BankAuthTask;
import com.checkout.payment.gateway.workflow.task.LoadPaymentTask;
import com.checkout.payment.gateway.workflow.task.PaymentInitTask;
import com.checkout.payment.gateway.workflow.task.PaymentValidationTask;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WorkflowConfiguration {
  @Bean("processPaymentWorkflow")
  public Workflow<ProcessPaymentContext> processPaymentWorkflow(
      PaymentValidationTask validationTask,
      PaymentInitTask paymentInitTask,
      BankAuthTask bankAuthTask) {
    return new Workflow<>(
        WorkflowType.PROCESS_PAYMENT,
        List.of(validationTask, paymentInitTask, bankAuthTask));
  }

  @Bean("getPaymentWorkflow")
  public Workflow<GetPaymentContext> getPaymentWorkflow(LoadPaymentTask loadPaymentTask) {
    return new Workflow<>(WorkflowType.GET_PAYMENT, List.of(loadPaymentTask));
  }
}
