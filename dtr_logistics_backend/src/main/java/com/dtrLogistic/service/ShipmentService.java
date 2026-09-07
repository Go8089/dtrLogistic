package com.dtrLogistic.service;

import com.dtrLogistic.dto.shipment.ShipmentResponse;
import com.dtrLogistic.entity.Booking;
import com.dtrLogistic.entity.BookingStatus;
import com.dtrLogistic.entity.Driver;
import com.dtrLogistic.entity.DriverStatus;
import com.dtrLogistic.entity.Shipment;
import com.dtrLogistic.entity.ShipmentStatus;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.entity.Vehicle;
import com.dtrLogistic.entity.VehicleStatus;
import com.dtrLogistic.repository.BookingRepository;
import com.dtrLogistic.repository.DriverRepository;
import com.dtrLogistic.repository.ShipmentRepository;
import com.dtrLogistic.repository.UserRepository;
import com.dtrLogistic.repository.VehicleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    public ShipmentService(
            ShipmentRepository shipmentRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository,
            VehicleRepository vehicleRepository,
            DriverRepository driverRepository) {

        this.shipmentRepository = shipmentRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
    }

    /**
     * Creates a shipment only when the booking is CONFIRMED.
     *
     * This method is intentionally idempotent:
     * if a shipment already exists for the booking,
     * the existing shipment is returned.
     */
    @Transactional
    public ShipmentResponse createForConfirmedBooking(Long bookingId) {

        if (bookingId == null) {
            throw new IllegalArgumentException("Booking ID is required");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Shipment can only be created for a confirmed booking"
            );
        }

        // Prevent duplicate shipment creation.
        List<Shipment> shipments =
        shipmentRepository.findByBookingIdOrderByCreatedAtAsc(bookingId);

        Shipment existingShipment =
        shipments.isEmpty() ? null : shipments.get(0);

        if (existingShipment != null) {
            return toResponse(existingShipment);
        }

        Shipment shipment = new Shipment();

        shipment.setBooking(booking);
        shipment.setTrackingNumber(generateTrackingNumber());
        shipment.setStatus(ShipmentStatus.CREATED);

        /*
         * Quote pickupDate is a LocalDate.
         * Shipment pickupDate is LocalDateTime.
         */
        if (booking.getQuote().getPickupDate() != null) {
            shipment.setPickupDate(
                    booking.getQuote()
                            .getPickupDate()
                            .atStartOfDay()
            );
        }

        shipment = shipmentRepository.save(shipment);

        return toResponse(shipment);
    }

    /**
     * Get customer's shipment history.
     */
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getShipmentHistory(String email) {

        User customer = getCustomer(email);

        return shipmentRepository
                .findByBookingCustomerOrderByCreatedAtDesc(customer)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Get one shipment belonging to the logged-in customer.
     */
    @Transactional(readOnly = true)
    public ShipmentResponse getShipment(
            String email,
            Long shipmentId) {

        User customer = getCustomer(email);

        Shipment shipment = shipmentRepository
                .findById(shipmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Shipment not found"));

        if (!shipment.getBooking()
                .getCustomer()
                .getId()
                .equals(customer.getId())) {

            throw new IllegalArgumentException("Shipment not found");
        }

        return toResponse(shipment);
    }

    private String generateTrackingNumber() {

        String trackingNumber;

        do {
            trackingNumber =
                    "DTR"
                    + System.currentTimeMillis()
                    + UUID.randomUUID()
                            .toString()
                            .substring(0, 6)
                            .toUpperCase();

        } while (shipmentRepository
                .existsByTrackingNumber(trackingNumber));

        return trackingNumber;
    }

    private User getCustomer(String email) {

        User customer = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        if (customer.getRole() == null
                || !"CUSTOMER".equals(customer.getRole().name())) {

            throw new IllegalArgumentException(
                    "Only customers can access shipments"
            );
        }

        return customer;
    }

    private ShipmentResponse toResponse(Shipment shipment) {

        ShipmentResponse response = new ShipmentResponse();

        response.setShipmentId(shipment.getId());
        response.setBookingId(
                shipment.getBooking().getId()
        );
        response.setCustomerId(
                shipment.getBooking()
                        .getCustomer()
                        .getId()
        );
        response.setTrackingNumber(
                shipment.getTrackingNumber()
        );
        response.setStatus(
                shipment.getStatus()
        );
        response.setPickupDate(
                shipment.getPickupDate()
        );
        response.setPickedUpAt(
                shipment.getPickedUpAt()
        );
        response.setDeliveredAt(
                shipment.getDeliveredAt()
        );
        response.setCreatedAt(
                shipment.getCreatedAt()
        );
        response.setUpdatedAt(
                shipment.getUpdatedAt()
        );

        response.setVehicleId(shipment.getVehicle().getId());
response.setVehicleRegistrationNumber(
        shipment.getVehicle().getRegistrationNumber()
);

response.setDriverId(shipment.getDriver().getId());
response.setDriverName(
        shipment.getDriver().getFullName()
);

        return response;
    }

    @Transactional(readOnly = true)
public List<ShipmentResponse> getAllShipments() {

    return shipmentRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
}


  @Transactional(readOnly = true)
public ShipmentResponse getShipmentById(Long shipmentId) {

    Shipment shipment = shipmentRepository
            .findById(shipmentId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Shipment not found"));

    return toResponse(shipment);
}


 @Transactional
public ShipmentResponse updateStatus(
        Long shipmentId,
        ShipmentStatus newStatus) {

    Shipment shipment = shipmentRepository
            .findById(shipmentId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Shipment not found"));

    ShipmentStatus currentStatus = shipment.getStatus();

    validateStatusTransition(currentStatus, newStatus);

    shipment.setStatus(newStatus);

    if (newStatus == ShipmentStatus.PICKED_UP
            && shipment.getPickedUpAt() == null) {

        shipment.setPickedUpAt(LocalDateTime.now());
    }

    if (newStatus == ShipmentStatus.DELIVERED
            && shipment.getDeliveredAt() == null) {

        shipment.setDeliveredAt(LocalDateTime.now());
    }

    shipment = shipmentRepository.save(shipment);

    return toResponse(shipment);
}

 private void validateStatusTransition(
        ShipmentStatus current,
        ShipmentStatus next) {

    if (current == next) {
        return;
    }

    boolean valid = switch (current) {

        case CREATED ->
                next == ShipmentStatus.PICKUP_SCHEDULED
                || next == ShipmentStatus.CANCELLED;

        case PICKUP_SCHEDULED ->
                next == ShipmentStatus.PICKED_UP
                || next == ShipmentStatus.CANCELLED;

        case PICKED_UP ->
                next == ShipmentStatus.IN_TRANSIT
                || next == ShipmentStatus.CANCELLED;

        case IN_TRANSIT ->
                next == ShipmentStatus.OUT_FOR_DELIVERY
                || next == ShipmentStatus.CANCELLED;

        case OUT_FOR_DELIVERY ->
                next == ShipmentStatus.DELIVERED;

        case DELIVERED, CANCELLED ->
                false;
    };

    if (!valid) {
        throw new IllegalArgumentException(
                "Invalid shipment status transition from "
                        + current + " to " + next
        );
    }
}

@Transactional
public ShipmentResponse assignVehicleAndDriver(
        Long shipmentId,
        Long vehicleId,
        Long driverId) {
                
        List<ShipmentStatus> activeStatuses = List.of(
        ShipmentStatus.CREATED,
        ShipmentStatus.PICKUP_SCHEDULED,
        ShipmentStatus.PICKED_UP,
        ShipmentStatus.IN_TRANSIT,
        ShipmentStatus.OUT_FOR_DELIVERY
);

    Shipment shipment = shipmentRepository.findById(shipmentId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Shipment not found"));
   
    Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Vehicle not found"));
                    if (shipmentRepository.existsByVehicleIdAndStatusIn(
        vehicle.getId(),
        activeStatuses
)) {
    throw new IllegalArgumentException(
            "Vehicle is already assigned to another active shipment"
    );
}

    Driver driver = driverRepository.findById(driverId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Driver not found"));

                    if (shipmentRepository.existsByDriverIdAndStatusIn(
        driver.getId(),
        activeStatuses
)) {
    throw new IllegalArgumentException(
            "Driver is already assigned to another active shipment"
    );
}
    if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
        throw new IllegalArgumentException(
                "Vehicle is not available"
        );
    }

    if (driver.getStatus() != DriverStatus.AVAILABLE) {
        throw new IllegalArgumentException(
                "Driver is not available"
        );
    }

    shipment.setVehicle(vehicle);
    shipment.setDriver(driver);

    vehicle.setStatus(VehicleStatus.ASSIGNED);
    driver.setStatus(DriverStatus.ASSIGNED);

    vehicleRepository.save(vehicle);
    driverRepository.save(driver);

    return toResponse(shipmentRepository.save(shipment));
}
}