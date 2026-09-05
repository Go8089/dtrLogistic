package com.dtrLogistic.controller;

import com.dtrLogistic.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentWebhookController {

    private final PaymentService paymentService;

    public PaymentWebhookController(
            PaymentService paymentService
    ) {
        this.paymentService = paymentService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(
            @RequestBody String rawPayload,
            @RequestHeader(
                    value = "X-Razorpay-Signature",
                    required = false
            )
            String signature
    ) {

        paymentService.processWebhook(
                rawPayload,
                signature
        );

        return ResponseEntity.ok().build();
    }
}