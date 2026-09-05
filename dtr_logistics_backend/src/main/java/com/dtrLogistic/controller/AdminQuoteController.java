package com.dtrLogistic.controller;

import com.dtrLogistic.dto.quote.ApproveQuoteRequest;
import com.dtrLogistic.dto.quote.QuoteResponse;
import com.dtrLogistic.dto.quote.RejectQuoteRequest;
import com.dtrLogistic.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/quotes")
@PreAuthorize("hasRole('ADMIN')")
public class AdminQuoteController {

    private final QuoteService quoteService;

    public AdminQuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @GetMapping
    public ResponseEntity<List<QuoteResponse>> getAllQuotes() {

        return ResponseEntity.ok(
                quoteService.getAllQuotes()
        );
    }

    @GetMapping("/{quoteId}")
    public ResponseEntity<QuoteResponse> getQuote(
            @PathVariable Long quoteId) {

        return ResponseEntity.ok(
                quoteService.getQuoteForAdmin(quoteId)
        );
    }

    @PutMapping("/{quoteId}/approve")
    public ResponseEntity<QuoteResponse> approveQuote(
            @PathVariable Long quoteId,
            @Valid @RequestBody ApproveQuoteRequest request) {

        return ResponseEntity.ok(
                quoteService.approveQuote(
                        quoteId,
                        request.getQuotedPrice(),
                        request.getValidUntil()
                )
        );
    }

    @PutMapping("/{quoteId}/reject")
    public ResponseEntity<QuoteResponse> rejectQuote(
            @PathVariable Long quoteId,
            @Valid @RequestBody RejectQuoteRequest request) {

        return ResponseEntity.ok(
                quoteService.rejectQuote(
                        quoteId,
                        request.getRejectionReason()
                )
        );
    }
}