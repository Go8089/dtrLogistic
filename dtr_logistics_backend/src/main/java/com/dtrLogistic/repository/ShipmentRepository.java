package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Shipment;
import com.dtrLogistic.entity.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    
    List<Shipment> findByBookingIdOrderByCreatedAtAsc(Long bookingId);
    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    List<Shipment> findByStatusOrderByCreatedAtDesc(
            ShipmentStatus status
    );

    List<Shipment> findByBookingCustomerOrderByCreatedAtDesc(
            com.dtrLogistic.entity.User customer
    );

    Optional<Shipment> findByIdAndDriverId(Long shipmentId, Long driverId);

    boolean existsByTrackingNumber(String trackingNumber);

    Optional<Shipment> findByIdAndBookingCustomerEmail(
        Long shipmentId,
        String email);

        boolean existsByVehicleIdAndStatusIn(
        Long vehicleId,
        Collection<ShipmentStatus> statuses
);

boolean existsByDriverIdAndStatusIn(
        Long driverId,
        Collection<ShipmentStatus> statuses
);
boolean existsByVehicleIdAndIdNotAndStatusIn(
        Long vehicleId,
        Long shipmentId,
        Collection<ShipmentStatus> statuses
);

boolean existsByDriverIdAndIdNotAndStatusIn(
        Long driverId,
        Long shipmentId,
        Collection<ShipmentStatus> statuses
);
}