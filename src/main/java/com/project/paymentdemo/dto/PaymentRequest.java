package com.project.paymentdemo.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long amount; // Сума в копійках! (100 грн = 10000)
    private String currency; // "uah", "usd"
    private String userEmail;
}
