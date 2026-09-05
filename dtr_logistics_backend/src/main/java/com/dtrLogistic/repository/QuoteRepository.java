package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Quote;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    List<Quote> findByCustomerOrderByCreatedAtDesc(User customer);

    Optional<Quote> findByIdAndCustomer(Long id, User customer);

    List<Quote> findByStatusOrderByCreatedAtDesc(
            com.dtrLogistic.entity.QuoteStatus status
    );
    
}