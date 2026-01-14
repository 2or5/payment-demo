package com.project.paymentdemo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Сума в копійках (cents), як вимагає Stripe
    // Наприклад: 1000 = 10.00 USD
    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false)
    private String currency; // "usd", "uah"

    // Email користувача (для історії)
    private String userEmail;

    // ID інтента від Stripe (наприклад: "pi_3MtwMdLkdIwHu7ix28a3tqPa")
    // Це важливо зберігати, щоб потім знайти платіж у Stripe Dashboard
    @Column(name = "stripe_payment_intent_id")
    private String paymentIntentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    // Час створення запису
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Автоматично ставимо дату при створенні
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
