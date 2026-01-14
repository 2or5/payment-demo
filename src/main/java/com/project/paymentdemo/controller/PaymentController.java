package com.project.paymentdemo.controller;

import com.project.paymentdemo.dto.PaymentRequest;
import com.project.paymentdemo.dto.PaymentResponse;
import com.project.paymentdemo.model.Payment;
import com.project.paymentdemo.model.PaymentStatus;
import com.project.paymentdemo.repository.PaymentRepository;
import com.project.paymentdemo.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService, PaymentRepository paymentRepository) {
        this.paymentService = paymentService;
    }

    @PostMapping("/stripe/create")
    public ResponseEntity<PaymentResponse> createPaymentViaStripe(@RequestBody PaymentRequest request) throws StripeException {
        PaymentResponse response = paymentService.createPaymentViaStripe(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public List<PaymentResponse> getAllPayments() {
        return paymentService.getAllPayments();
    }
}
