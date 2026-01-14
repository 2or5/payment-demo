package com.project.paymentdemo.service;

import com.project.paymentdemo.dto.PaymentRequest;
import com.project.paymentdemo.dto.PaymentResponse;
import com.project.paymentdemo.model.Payment;
import com.project.paymentdemo.model.PaymentStatus;
import com.project.paymentdemo.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    @Transactional
    public PaymentResponse createPaymentViaStripe(PaymentRequest request) throws StripeException {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(request.getAmount())
                .setCurrency(request.getCurrency())
                .setReceiptEmail(request.getUserEmail())
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)   // set that support Apple Pay, Google Pay
                                .build()
                )
                .build();
        // This method send http request on server Stripe
        PaymentIntent paymentIntent = PaymentIntent.create(params);

        // Make object to save in our db
        Payment payment = Payment.builder()
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .userEmail(request.getUserEmail())
                .paymentIntentId(paymentIntent.getId())
                .status(PaymentStatus.PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        return PaymentResponse.builder()
                .paymentId(savedPayment.getId())
                // Special key which we return to front end
                .clientSecret(paymentIntent.getClientSecret())
                .build();
    }

    public List<PaymentResponse> getAllPayments()  {
        List<Payment> list = paymentRepository.findAll();

        return list.stream()
                .map(payment -> PaymentResponse.builder()
                        .paymentId(payment.getId())
                        .clientSecret(payment.getPaymentIntentId())
                        .build())
                .toList();
    }

    public Optional<Payment> findByPaymentIntentId(String id) {
        return paymentRepository.findByPaymentIntentId(id);
    }
}
