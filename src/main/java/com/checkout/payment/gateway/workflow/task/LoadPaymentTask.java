package com.checkout.payment.gateway.workflow.task;

import com.checkout.payment.gateway.domain.Payment;
import com.checkout.payment.gateway.exception.PaymentGatewayError;
import com.checkout.payment.gateway.exception.PaymentGatewayException;
import com.checkout.payment.gateway.repository.PaymentRepository;
import com.checkout.payment.gateway.workflow.WorkflowTask;
import com.checkout.payment.gateway.workflow.context.GetPaymentContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LoadPaymentTask implements WorkflowTask<GetPaymentContext> {
  @Autowired
  private PaymentRepository paymentRepository;

  @Override
  public void execute(GetPaymentContext context) {
    Payment payment = paymentRepository.findById(context.getPaymentId())
        .orElseThrow(() -> new PaymentGatewayException(
            PaymentGatewayError.DB_NOT_FOUND_ERROR,
            "Payment not found: " + context.getPaymentId()));

    context.setPayment(payment);
  }
}
