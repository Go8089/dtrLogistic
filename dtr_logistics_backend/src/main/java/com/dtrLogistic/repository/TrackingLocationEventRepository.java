package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Shipment;
import com.dtrLogistic.entity.TrackingLocationEvent;
import com.dtrLogistic.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrackingLocationEventRepository
        extends JpaRepository<TrackingLocationEvent, Long> {

    List<TrackingLocationEvent>
    findByShipmentOrderByRecordedAtAsc(Shipment shipment);

    List<TrackingLocationEvent>
    findByVehicleOrderByRecordedAtDesc(Vehicle vehicle);

    Optional<TrackingLocationEvent>
    findFirstByShipmentOrderByRecordedAtDesc(Shipment shipment);
}