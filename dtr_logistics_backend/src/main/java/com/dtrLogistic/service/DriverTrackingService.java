package com.dtrLogistic.service;

import com.dtrLogistic.dto.tracking.DriverLocationRequest;
import com.dtrLogistic.dto.tracking.LiveTrackingLocation;
import com.dtrLogistic.entity.Driver;
import com.dtrLogistic.entity.Shipment;
import com.dtrLogistic.entity.ShipmentStatus;
import com.dtrLogistic.entity.TrackingLocationEvent;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.DriverRepository;
import com.dtrLogistic.repository.ShipmentRepository;
import com.dtrLogistic.repository.TrackingLocationEventRepository;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DriverTrackingService {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final ShipmentRepository shipmentRepository;
    private final TrackingLocationEventRepository trackingRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public DriverTrackingService(
            UserRepository userRepository,
            DriverRepository driverRepository,
            ShipmentRepository shipmentRepository,
            TrackingLocationEventRepository trackingRepository,
            SimpMessagingTemplate messagingTemplate) {

        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
        this.shipmentRepository = shipmentRepository;
        this.trackingRepository = trackingRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public void recordLocation(
            String email,
            Long shipmentId,
            DriverLocationRequest request) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Driver driver = driverRepository.findByUser(user)
                .orElseThrow(() ->
                        new IllegalArgumentException("Driver profile not found"));

        Shipment shipment = shipmentRepository
                .findByIdAndDriverId(shipmentId, driver.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Shipment is not assigned to this driver"));

        if (shipment.getVehicle() == null) {
            throw new IllegalArgumentException(
                    "No vehicle assigned to this shipment");
        }

        ShipmentStatus status = shipment.getStatus();

        if (status != ShipmentStatus.PICKED_UP
                && status != ShipmentStatus.IN_TRANSIT
                && status != ShipmentStatus.OUT_FOR_DELIVERY) {

            throw new IllegalArgumentException(
                    "GPS tracking is not active for this shipment");
        }

        TrackingLocationEvent event = new TrackingLocationEvent();

        event.setShipment(shipment);
        event.setVehicle(shipment.getVehicle());
        event.setLatitude(request.getLatitude());
        event.setLongitude(request.getLongitude());

        trackingRepository.save(event);

        LiveTrackingLocation location = new LiveTrackingLocation();

location.setShipmentId(shipment.getId());
location.setVehicleId(shipment.getVehicle().getId());
location.setTrackingNumber(shipment.getTrackingNumber());
location.setLatitude(event.getLatitude());
location.setLongitude(event.getLongitude());
location.setRecordedAt(event.getRecordedAt());

messagingTemplate.convertAndSend(
        "/topic/tracking/" + shipment.getId(),
        location
);
    }
}