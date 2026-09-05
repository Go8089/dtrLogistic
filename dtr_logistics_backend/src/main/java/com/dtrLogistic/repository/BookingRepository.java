package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Booking;
import com.dtrLogistic.entity.Quote;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    Optional<Booking> findByQuote(Quote quote);

    Optional<Booking> findByQuoteId(Long quoteId);

    List<Booking> findByCustomerOrderByCreatedAtDesc(User customer);

    Optional<Booking> findByIdAndCustomer(
            Long id,
            User customer
    );
}