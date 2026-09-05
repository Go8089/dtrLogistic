package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Booking;
import com.dtrLogistic.entity.Payment;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingOrderByCreatedAtDesc(Booking booking);

    Optional<Payment> findFirstByBookingOrderByCreatedAtDesc(Booking booking);

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    Optional<Payment> findByGatewayPaymentId(String gatewayPaymentId);

    List<Payment> findByCustomerOrderByCreatedAtDesc(User customer);

    Optional<Payment> findByIdAndCustomer(Long id, User customer);

    boolean existsByGatewayOrderId(String gatewayOrderId);

    boolean existsByGatewayPaymentId(String gatewayPaymentId);
}