package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Booking;
import com.dtrLogistic.entity.BookingCancellation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingCancellationRepository
        extends JpaRepository<BookingCancellation, Long> {

    Optional<BookingCancellation> findByBooking(Booking booking);

    boolean existsByBooking(Booking booking);
}