package com.dtrLogistic.service;

import com.dtrLogistic.dto.booking.BookingResponse;
import com.dtrLogistic.entity.*;
import com.dtrLogistic.notification.NotificationType;
import com.dtrLogistic.repository.BookingCancellationRepository;
import com.dtrLogistic.repository.BookingRepository;
import com.dtrLogistic.repository.PaymentRepository;
import com.dtrLogistic.repository.QuoteRepository;
import com.dtrLogistic.repository.UserRepository;
import com.dtrLogistic.service.notificationservice.NotificationDeliveryService;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final QuoteRepository quoteRepository;
    private final UserRepository userRepository;
    private final BookingCancellationRepository bookingCancellationRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationDeliveryService notificationDeliveryService;
    public BookingService(
            BookingRepository bookingRepository,
            QuoteRepository quoteRepository,
            UserRepository userRepository,
            BookingCancellationRepository bookingCancellationRepository,
            PaymentRepository paymentRepository,
         NotificationDeliveryService notificationDeliveryService) {

        this.bookingRepository = bookingRepository;
        this.quoteRepository = quoteRepository;
        this.userRepository = userRepository;
         this.bookingCancellationRepository = bookingCancellationRepository;
         this.paymentRepository = paymentRepository;
         this.notificationDeliveryService = notificationDeliveryService;
}
    

    @Transactional
    public BookingResponse createBooking(
            String email,
            Long quoteId) {

        User customer = getCustomer(email);

        Quote quote = quoteRepository
                .findByIdAndCustomer(quoteId, customer)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Quote not found"
                        )
                );

        /*
         * Quote must have been accepted by the customer.
         */
        if (quote.getStatus() != QuoteStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Only accepted quotes can be booked"
            );
        }

        /*
         * Check quote validity again.
         */
        if (quote.getValidUntil() == null ||
                !quote.getValidUntil()
                        .isAfter(LocalDateTime.now())) {

            quote.setStatus(QuoteStatus.EXPIRED);
            quoteRepository.save(quote);

            throw new IllegalArgumentException(
                    "Quote has expired"
            );
        }

        /*
         * Make sure this quote has not already
         * been converted into a booking.
         */
        if (bookingRepository.findByQuote(quote).isPresent()) {
            throw new IllegalArgumentException(
                    "Booking already exists for this quote"
            );
        }

        /*
         * Approved quote must have a price.
         */
        if (quote.getQuotedPrice() == null) {
            throw new IllegalArgumentException(
                    "Quote price is missing"
            );
        }

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setQuote(quote);

        /*
         * Copy the accepted quote price into booking.
         */
        booking.setAmount(
                quote.getQuotedPrice()
        );

        booking.setStatus(
                BookingStatus.PENDING_PAYMENT
        );

        Booking savedBooking =
                bookingRepository.save(booking);


        notificationDeliveryService.send(
        savedBooking.getCustomer(),
        NotificationType.BOOKING_CREATED,
        "Booking Created",
        "Your booking has been created successfully.",
        "BOOKING",
        savedBooking.getId()
);        
        return toResponse(savedBooking);
    }

    @Transactional
    public List<BookingResponse> getCustomerBookings(
            String email) {

        User customer = getCustomer(email);

        return bookingRepository
                .findByCustomerOrderByCreatedAtDesc(customer)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse getCustomerBooking(
            String email,
            Long bookingId) {

        User customer = getCustomer(email);

        Booking booking = bookingRepository
                .findByIdAndCustomer(bookingId, customer)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found"
                        )
                );

        return toResponse(booking);
    }

    private User getCustomer(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"
                        )
                );

        if (user.getRole() == null ||
                !user.getRole()
                        .name()
                        .equals("CUSTOMER")) {

            throw new IllegalArgumentException(
                    "Customer not found"
            );
        }

        return user;
    }

    private BookingResponse toResponse(
            Booking booking) {

        BookingResponse response = new BookingResponse();

response.setBookingId(booking.getId());
response.setQuoteId(booking.getQuote().getId());
response.setCustomerId(booking.getCustomer().getId());
response.setAmount(booking.getAmount());
response.setStatus(booking.getStatus());
response.setCreatedAt(booking.getCreatedAt());

bookingCancellationRepository
        .findByBooking(booking)
        .ifPresent(cancellation -> {
            response.setCancellationReason(cancellation.getReason());
            response.setCancelledBy(
                    cancellation.getCancelledBy().name()
            );
            response.setRefundRequired(
                    cancellation.isRefundRequired()
            );
            response.setCancelledAt(
                    cancellation.getCancelledAt()
            );
        });

return response;
    }

@Transactional
public BookingResponse cancelBooking(
        String email,
        Long bookingId,
        String reason) {

    User customer = getCustomer(email);

    Booking booking = bookingRepository
            .findByIdAndCustomer(bookingId, customer)
            .orElseThrow(() ->
                    new IllegalArgumentException("Booking not found"));

    // Idempotent cancellation
    if (booking.getStatus() == BookingStatus.CANCELLED) {
        return toResponse(booking);
    }

    boolean refundRequired = false;

    if (booking.getStatus() == BookingStatus.PENDING_PAYMENT) {

        refundRequired = false;

    } else if (booking.getStatus() == BookingStatus.COD_PENDING) {

        // COD cancellation does not require refund
        refundRequired = false;

    } else if ( booking.getStatus() == BookingStatus.CONFIRMED) {

        // Online payment was already completed.
        refundRequired = true;

    } else {
        throw new IllegalArgumentException(
                "Booking cannot be cancelled in its current status"
        );
    }

    
     booking.setStatus(BookingStatus.CANCELLED);
    booking = bookingRepository.save(booking);

    if (!bookingCancellationRepository.existsByBooking(booking)) {

        BookingCancellation cancellation =
                new BookingCancellation();

        cancellation.setBooking(booking);
        cancellation.setCancelledByUser(customer);
        cancellation.setCancelledBy(CancelledBy.CUSTOMER);
        cancellation.setReason(reason);
        cancellation.setRefundRequired(refundRequired);

        bookingCancellationRepository.save(cancellation);
    }

    notificationDeliveryService.send(
        booking.getCustomer(),
        NotificationType.BOOKING_CANCELLED,
        "Booking Cancelled",
        "Your booking has been cancelled.",
        "BOOKING",
        booking.getId()
);

    return toResponse(booking);
 }

 public List<BookingResponse> getBookingHistory(String email)
  {

    User customer = getCustomer(email);

    return bookingRepository
            .findByCustomerOrderByCreatedAtDesc(customer)
            .stream()
            .map(this::toResponse)
            .toList();
 }
 
}