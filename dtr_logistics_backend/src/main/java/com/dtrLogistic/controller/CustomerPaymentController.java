package com.dtrLogistic.controller;

import com.dtrLogistic.dto.payment.CreatePaymentRequest;
import com.dtrLogistic.dto.payment.PaymentResponse;
import com.dtrLogistic.dto.payment.VerifyPaymentRequest;
import com.dtrLogistic.service.PaymentService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.dtrLogistic.dto.payment.VerifyPaymentRequest;
@RestController
@RequestMapping("/api/customer/payments")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerPaymentController {

    private final PaymentService paymentService;

    public CustomerPaymentController(
            PaymentService paymentService
    ) {
        this.paymentService = paymentService;
    }

    @PostMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> createPayment(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody CreatePaymentRequest request
    ) {

        String email = authentication.getName();

        PaymentResponse response =
                paymentService.createPayment(
                        email,
                        bookingId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{paymentId}/verify")
public ResponseEntity<PaymentResponse> verifyPayment(
        Authentication authentication,
        @PathVariable Long paymentId,
        @Valid @RequestBody VerifyPaymentRequest request
) {

    String email = authentication.getName();

    PaymentResponse response =
            paymentService.verifyPayment(
                    email,
                    paymentId,
                    request
            );

    return ResponseEntity.ok(response);
}

@GetMapping("/history")
public ResponseEntity<List<PaymentResponse>> getPaymentHistory(
        Authentication authentication) {

    return ResponseEntity.ok(
            paymentService.getPaymentHistory(
                    authentication.getName()
            )
    );
}
}