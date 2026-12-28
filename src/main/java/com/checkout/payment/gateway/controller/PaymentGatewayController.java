package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.model.PaymentResponse;
import com.checkout.payment.gateway.model.ProcessPaymentRequest;
import com.checkout.payment.gateway.service.PaymentService;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payment_gateway")
public class PaymentGatewayController {

  @Autowired
  private PaymentService paymentService;

  @PostMapping("/payment")
  public ResponseEntity<PaymentResponse> processPayment(
      @RequestBody ProcessPaymentRequest request) {
    return new ResponseEntity<>(paymentService.processPayment(request), HttpStatus.OK);
  }

  @GetMapping("/payment/{id}")
  public ResponseEntity<PaymentResponse> getPaymentById(
      @PathVariable UUID id) {
    return new ResponseEntity<>(paymentService.getPayment(id), HttpStatus.OK);
  }
}
