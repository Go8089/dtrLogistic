package com.dtrLogistic.controller.admin;

import com.dtrLogistic.entity.Payment;
import com.dtrLogistic.entity.PaymentStatus;
import com.dtrLogistic.entity.Booking;
import com.dtrLogistic.entity.BookingStatus;
import com.dtrLogistic.repository.PaymentRepository;
import com.dtrLogistic.repository.BookingRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/payments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPaymentController {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public AdminPaymentController(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    @PutMapping("/{paymentId}/cod-collected")
    public ResponseEntity<Void> markCodCollected(
            @PathVariable Long paymentId
    ) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment not found"
                        ));

        if (payment.getPaymentMethod() != com.dtrLogistic.entity.PaymentMethod.COD) {
            throw new IllegalArgumentException(
                    "Payment is not COD"
            );
        }

        if (payment.getStatus() == PaymentStatus.COD_COLLECTED) {
            return ResponseEntity.ok().build();
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "COD payment cannot be collected in current state"
            );
        }

        Booking booking = payment.getBooking();

        if (booking.getStatus() != BookingStatus.COD_PENDING) {
            throw new IllegalArgumentException(
                    "Booking is not awaiting COD collection"
            );
        }

        payment.setStatus(PaymentStatus.COD_COLLECTED);
        paymentRepository.save(payment);

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        return ResponseEntity.ok().build();
    }
}