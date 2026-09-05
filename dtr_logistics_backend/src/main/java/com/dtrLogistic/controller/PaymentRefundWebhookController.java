package com.dtrLogistic.controller;

import com.dtrLogistic.service.RefundService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentRefundWebhookController {

    private final RefundService refundService;

    public PaymentRefundWebhookController(
            RefundService refundService
    ) {
        this.refundService = refundService;
    }

    @PostMapping("/refund-webhook")
    public ResponseEntity<Void> handleRefundWebhook(
            @RequestBody String rawPayload,
            @RequestHeader(
                    value = "X-Razorpay-Signature",
                    required = false
            ) String signature
    ) {

        refundService.processRefundWebhook(
                rawPayload,
                signature
        );

        return ResponseEntity.ok().build();
    }
}