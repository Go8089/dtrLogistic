package com.dtrLogistic.service;

import com.dtrLogistic.dto.quote.CreateQuoteRequest;
import com.dtrLogistic.dto.quote.QuoteResponse;
import com.dtrLogistic.entity.Quote;
import com.dtrLogistic.entity.QuoteStatus;
import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.QuoteRepository;
import com.dtrLogistic.repository.UserRepository;
import com.dtrLogistic.service.notificationservice.NotificationDeliveryService;
import com.dtrLogistic.notification.NotificationType;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final UserRepository userRepository;
    private final NotificationDeliveryService notificationDeliveryService;
    public QuoteService(
            QuoteRepository quoteRepository,
            UserRepository userRepository,
        NotificationDeliveryService notificationDeliveryService) {

        this.quoteRepository = quoteRepository;
        this.userRepository = userRepository;
        this.notificationDeliveryService = notificationDeliveryService;
    }

    @Transactional
    public QuoteResponse createQuote(
            String email,
            CreateQuoteRequest request) {

        User customer = getCustomer(email);

        Quote quote = new Quote();

        // Customer comes from JWT, NOT from request body
        quote.setCustomer(customer);

        quote.setPickupLocation(
                request.getPickupLocation().trim()
        );

        quote.setDeliveryLocation(
                request.getDeliveryLocation().trim()
        );

        quote.setCargoType(
                request.getCargoType().trim()
        );

        quote.setWeight(request.getWeight());

        quote.setVehicleCategory(
                request.getVehicleCategory().trim()
        );

        quote.setBodyType(
                request.getBodyType().trim()
        );

        quote.setContainerSize(
                request.getContainerSize().trim()
        );

        quote.setPickupDate(request.getPickupDate());

        // Backend controls these fields
        quote.setStatus(QuoteStatus.PENDING);

        quote.setQuotedPrice(null);
        quote.setValidUntil(null);
        quote.setRejectionReason(null);

        Quote savedQuote = quoteRepository.save(quote);

        // Notify customer
List<User> admins = new ArrayList<>();

admins.addAll(
        userRepository.findByRoleOrderByCreatedAtDesc(Role.ADMIN)
);

admins.addAll(
        userRepository.findByRoleOrderByCreatedAtDesc(Role.SUPER_ADMIN)
);

for (User admin : admins) {

    notificationDeliveryService.send(
            admin,
            NotificationType.QUOTE_CREATED,
            "New Quote Request",
            "A new customer quote request has been submitted.",
            "QUOTE",
            savedQuote.getId()
    );
}
        return toResponse(savedQuote);
    }

    private User getCustomer(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"
                        )
                );

        if (user.getRole() == null ||
                !user.getRole().name().equals("CUSTOMER")) {

            throw new IllegalArgumentException(
                    "Customer not found"
            );
        }

        return user;
    }

    private QuoteResponse toResponse(Quote quote) {

        return new QuoteResponse(
                quote.getId(),
                quote.getCustomer().getId(),
                quote.getPickupLocation(),
                quote.getDeliveryLocation(),
                quote.getCargoType(),
                quote.getWeight(),
                quote.getVehicleCategory(),
                quote.getBodyType(),
                quote.getContainerSize(),
                quote.getPickupDate(),
                quote.getQuotedPrice(),
                quote.getStatus(),
                quote.getValidUntil(),
                quote.getRejectionReason(),
                quote.getCreatedAt(),
                quote.getNumberofVehicle()
        );
    }

    @Transactional
public List<QuoteResponse> getCustomerQuoteHistory(String email) {

    User customer = getCustomer(email);

    return quoteRepository
            .findByCustomerOrderByCreatedAtDesc(customer)
            .stream()
            .map(this::toResponse)
            .toList();
}

@Transactional
public QuoteResponse getCustomerQuote(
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

    return toResponse(quote);
}

@Transactional
public List<QuoteResponse> getAllQuotes() {

    return quoteRepository
            .findAll(org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC,
                    "createdAt"
            ))
            .stream()
            .map(this::toResponse)
            .toList();
}

@Transactional
public QuoteResponse getQuoteForAdmin(Long quoteId) {

    Quote quote = quoteRepository.findById(quoteId)
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "Quote not found"
                    )
            );

    return toResponse(quote);
}

@Transactional
public QuoteResponse approveQuote(
        Long quoteId,
        BigDecimal quotedPrice,
        LocalDateTime validUntil) {

    Quote quote = quoteRepository.findById(quoteId)
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "Quote not found"
                    )
            );

    if (quote.getStatus() != QuoteStatus.PENDING) {
        throw new IllegalArgumentException(
                "Only pending quotes can be approved"
        );
    }

    if (validUntil == null ||
            !validUntil.isAfter(LocalDateTime.now())) {

        throw new IllegalArgumentException(
                "validUntil must be in the future"
        );
    }

    quote.setQuotedPrice(quotedPrice);
    quote.setValidUntil(validUntil);
    quote.setStatus(QuoteStatus.APPROVED);
    quote.setRejectionReason(null);

    Quote savedQuote = quoteRepository.save(quote);

    notificationDeliveryService.send(
        savedQuote.getCustomer(),
        NotificationType.QUOTE_APPROVED,
        "Quote Approved",
        "Your quote has been approved. You can now proceed with your booking.",
        "QUOTE",
        savedQuote.getId()
);

    return toResponse(savedQuote);
}

@Transactional
public QuoteResponse rejectQuote(
        Long quoteId,
        String rejectionReason) {

    Quote quote = quoteRepository.findById(quoteId)
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "Quote not found"
                    )
            );

    if (quote.getStatus() != QuoteStatus.PENDING) {
        throw new IllegalArgumentException(
                "Only pending quotes can be rejected"
        );
    }

    quote.setStatus(QuoteStatus.REJECTED);
    quote.setRejectionReason(
            rejectionReason.trim()
    );

    quote.setQuotedPrice(null);
    quote.setValidUntil(null);

    Quote savedQuote = quoteRepository.save(quote);
    

    notificationDeliveryService.send(
        savedQuote.getCustomer(),
        NotificationType.QUOTE_REJECTED,
        "Quote Rejected",
        "Your quote request has been rejected. Please check the rejection reason.",
        "QUOTE",
        savedQuote.getId()
);


    return toResponse(savedQuote);
}

@Transactional
public QuoteResponse acceptQuote(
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

    // Only approved quotes can be accepted
    if (quote.getStatus() != QuoteStatus.APPROVED) {
        throw new IllegalArgumentException(
                "Only approved quotes can be accepted"
        );
    }

    // Check quote expiration
    if (quote.getValidUntil() == null ||
            !quote.getValidUntil().isAfter(LocalDateTime.now())) {

        quote.setStatus(QuoteStatus.EXPIRED);

        quoteRepository.save(quote);

        throw new IllegalArgumentException(
                "Quote has expired"
        );
    }

    // Customer accepts the approved quote
    quote.setStatus(QuoteStatus.ACCEPTED);

    Quote savedQuote = quoteRepository.save(quote);

    return toResponse(savedQuote);
}


}