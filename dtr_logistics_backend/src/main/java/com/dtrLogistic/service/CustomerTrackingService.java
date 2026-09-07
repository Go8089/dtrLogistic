package com.dtrLogistic.service;

import com.dtrLogistic.dto.tracking.CustomerTrackingResponse;
import com.dtrLogistic.dto.tracking.TrackingLocationResponse;
import com.dtrLogistic.entity.Shipment;
import com.dtrLogistic.entity.TrackingLocationEvent;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.ShipmentRepository;
import com.dtrLogistic.repository.TrackingLocationEventRepository;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerTrackingService {

    private final UserRepository userRepository;
    private final ShipmentRepository shipmentRepository;
    private final TrackingLocationEventRepository trackingRepository;

    public CustomerTrackingService(
            UserRepository userRepository,
            ShipmentRepository shipmentRepository,
            TrackingLocationEventRepository trackingRepository) {

        this.userRepository = userRepository;
        this.shipmentRepository = shipmentRepository;
        this.trackingRepository = trackingRepository;
    }

    public TrackingLocationResponse getLatestLocation(
            String email,
            Long shipmentId) {

        Shipment shipment = getCustomerShipment(email, shipmentId);

        TrackingLocationEvent event =
                trackingRepository
                        .findFirstByShipmentOrderByRecordedAtDesc(shipment)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "No tracking location available"));

        return toResponse(event);
    }

    public List<TrackingLocationResponse> getLocationHistory(
            String email,
            Long shipmentId) {

        Shipment shipment = getCustomerShipment(email, shipmentId);

        return trackingRepository
                .findByShipmentOrderByRecordedAtAsc(shipment)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Shipment getCustomerShipment(
            String email,
            Long shipmentId) {

        User customer = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (customer.getRole() == null
                || !customer.getRole().name().equals("CUSTOMER")) {
            throw new IllegalArgumentException("Customer access required");
        }

        return shipmentRepository
                .findByIdAndBookingCustomerEmail(
                        shipmentId,
                        customer.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Shipment not found"));
    }

    private TrackingLocationResponse toResponse(
            TrackingLocationEvent event) {

        TrackingLocationResponse response =
                new TrackingLocationResponse();

        response.setLatitude(event.getLatitude());
        response.setLongitude(event.getLongitude());
        response.setRecordedAt(event.getRecordedAt());

        return response;
    }

    public CustomerTrackingResponse getTracking(
        String email,
        Long shipmentId
) {
    User customer = getCustomer(email);

    Shipment shipment = shipmentRepository
            .findByIdAndBookingCustomerEmail(
                    shipmentId,
                    customer.getEmail()
            )
            .orElseThrow(() ->
                    new IllegalArgumentException("Shipment not found")
            );

    TrackingLocationEvent latest =
            trackingRepository
                    .findFirstByShipmentOrderByRecordedAtDesc(shipment)
                    .orElse(null);

    CustomerTrackingResponse response =
            new CustomerTrackingResponse();

    response.setShipmentId(shipment.getId());
    response.setBookingId(shipment.getBooking().getId());
    response.setTrackingNumber(shipment.getTrackingNumber());
    response.setStatus(shipment.getStatus());

    if (shipment.getVehicle() != null) {
        response.setVehicleId(shipment.getVehicle().getId());
        response.setVehicleRegistrationNumber(
                shipment.getVehicle().getRegistrationNumber()
        );
    }

    if (latest != null) {
        response.setLatitude(latest.getLatitude());
        response.setLongitude(latest.getLongitude());
        response.setLastLocationAt(latest.getRecordedAt());
    }

    return response;
}
}
