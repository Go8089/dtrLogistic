package com.dtrLogistic.controller.admin;

import com.dtrLogistic.dto.payment.CreateRefundRequest;
import com.dtrLogistic.dto.payment.RefundResponse;
import com.dtrLogistic.service.RefundService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/refunds")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRefundController {

    private final RefundService refundService;

    public AdminRefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping("/payment/{paymentId}")
    public ResponseEntity<RefundResponse> createRefund(
            @PathVariable Long paymentId,
            @Valid @RequestBody CreateRefundRequest request
    ) {

        return ResponseEntity.ok(
                refundService.createRefund(paymentId, request)
        );
    }

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<RefundResponse>> getRefunds(
            @PathVariable Long paymentId
    ) {

        return ResponseEntity.ok(
                refundService.getRefundsForPayment(paymentId)
        );
    }
}