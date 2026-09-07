package com.dtrLogistic.dto.tracking;

import com.dtrLogistic.entity.ShipmentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CustomerTrackingResponse {

    private Long shipmentId;
    private Long bookingId;
    private String trackingNumber;
    private ShipmentStatus status;

    private Long vehicleId;
    private String vehicleRegistrationNumber;

    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime lastLocationAt;

    // Getters
    public Long getShipmentId() {
        return shipmentId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public String getVehicleRegistrationNumber() {
        return vehicleRegistrationNumber;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public LocalDateTime getLastLocationAt() {
        return lastLocationAt;
    }

    // Setters
    public void setShipmentId(Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public void setVehicleRegistrationNumber(String vehicleRegistrationNumber) {
        this.vehicleRegistrationNumber = vehicleRegistrationNumber;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public void setLastLocationAt(LocalDateTime lastLocationAt) {
        this.lastLocationAt = lastLocationAt;
    }
}
