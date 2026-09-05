package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Payment;
import com.dtrLogistic.entity.Refund;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefundRepository extends JpaRepository<Refund, Long> {

    List<Refund> findByPaymentOrderByCreatedAtDesc(Payment payment);

    List<Refund> findByCustomerOrderByCreatedAtDesc(User customer);

    Optional<Refund> findByGatewayRefundId(String gatewayRefundId);

    boolean existsByGatewayRefundId(String gatewayRefundId);
}