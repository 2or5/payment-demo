package com.project.paymentdemo.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.project.paymentdemo.model.Payment;
import com.project.paymentdemo.model.PaymentStatus;
import com.project.paymentdemo.repository.PaymentRepository;
import com.project.paymentdemo.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stripe")
@RequiredArgsConstructor
public class WebhookController {

    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeEvent(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        Event event;

        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (SignatureVerificationException e) {
            System.out.println("Error signature");
            return ResponseEntity.badRequest().body("Invalid signature");
        } catch (Exception e) {
            System.out.println("Error parse: " + e.getMessage());
            return ResponseEntity.badRequest().body("Invalid payload");
        }

        if ("payment_intent.succeeded".equals(event.getType())) {

            String stripeId = null;

            try {
                if (event.getDataObjectDeserializer().getObject().isPresent()) {
                    PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().getObject().get();
                    stripeId = paymentIntent.getId();
                }
                else {
                    String rawJson = event.getDataObjectDeserializer().getRawJson();

                    JsonObject jsonObject = JsonParser.parseString(rawJson).getAsJsonObject();

                    if (jsonObject.has("id")) {
                        stripeId = jsonObject.get("id").getAsString();
                    }
                }
            } catch (Exception e) {
                System.out.println("Critical error parse id " + e.getMessage());
                e.printStackTrace();
            }

            if (stripeId != null) {
                System.out.println("ID" + stripeId);

                var paymentOpt = paymentService.findByPaymentIntentId(stripeId);

                if (paymentOpt.isPresent()) {
                    Payment payment = paymentOpt.get();
                    payment.setStatus(PaymentStatus.SUCCESS);
                    paymentRepository.save(payment);
                    System.out.println("Status changed successfully");
                } else {
                    System.out.println("Payment with this id doesnt exist");
                }
            } else {
                System.out.println("Cant got id from any option");
            }
        }

        return ResponseEntity.ok("Received");
    }
}