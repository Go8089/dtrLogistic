package com.dtrLogistic.controller;

import com.dtrLogistic.dto.booking.BookingResponse;
import com.dtrLogistic.dto.booking.CancelBookingRequest;
import com.dtrLogistic.service.BookingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/bookings")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerBookingController {

    private final BookingService bookingService;

    public CustomerBookingController(
            BookingService bookingService) {

        this.bookingService = bookingService;
    }

    @PostMapping("/quote/{quoteId}")
    public ResponseEntity<BookingResponse> createBooking(
            Authentication authentication,
            @PathVariable Long quoteId) {

        String email = authentication.getName();

        BookingResponse response =
                bookingService.createBooking(
                        email,
                        quoteId
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>>
    getCustomerBookings(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                bookingService.getCustomerBookings(email)
        );
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse>
    getCustomerBooking(
            Authentication authentication,
            @PathVariable Long bookingId) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                bookingService.getCustomerBooking(
                        email,
                        bookingId
                )
        );
    }

    @PutMapping("/{bookingId}/cancel")
public ResponseEntity<BookingResponse> cancelBooking(
        Authentication authentication,
        @PathVariable Long bookingId,
        @Valid @RequestBody CancelBookingRequest request) {

    return ResponseEntity.ok(
            bookingService.cancelBooking(
                    authentication.getName(),
                    bookingId,
                    request.getReason()
            )
    );
}
@GetMapping("/history")
public ResponseEntity<List<BookingResponse>> getBookingHistory(
        Authentication authentication) {

    return ResponseEntity.ok(
            bookingService.getBookingHistory(
                    authentication.getName()
            )
    );
}

}