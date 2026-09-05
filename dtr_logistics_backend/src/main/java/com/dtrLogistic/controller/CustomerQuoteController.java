package com.dtrLogistic.controller;

import com.dtrLogistic.dto.quote.CreateQuoteRequest;
import com.dtrLogistic.dto.quote.QuoteResponse;
import com.dtrLogistic.service.QuoteService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/quotes")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerQuoteController {

    private final QuoteService quoteService;

    public CustomerQuoteController(
            QuoteService quoteService) {

        this.quoteService = quoteService;
    }

    @PostMapping
    public ResponseEntity<QuoteResponse> createQuote(
            Authentication authentication,
            @Valid @RequestBody CreateQuoteRequest request) {

        String email = authentication.getName();

        QuoteResponse response =
                quoteService.createQuote(email, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
public ResponseEntity<List<QuoteResponse>> getQuoteHistory(
        Authentication authentication) {

    String email = authentication.getName();

    return ResponseEntity.ok(
            quoteService.getCustomerQuoteHistory(email)
    );
}

@GetMapping("/{quoteId}")
public ResponseEntity<QuoteResponse> getQuote(
        Authentication authentication,
        @PathVariable Long quoteId) {

    String email = authentication.getName();

    return ResponseEntity.ok(
            quoteService.getCustomerQuote(email, quoteId)
    );
}

@PutMapping("/{quoteId}/accept")
public ResponseEntity<QuoteResponse> acceptQuote(
        Authentication authentication,
        @PathVariable Long quoteId) {

    String email = authentication.getName();

    return ResponseEntity.ok(
            quoteService.acceptQuote(email, quoteId)
    );
}
}