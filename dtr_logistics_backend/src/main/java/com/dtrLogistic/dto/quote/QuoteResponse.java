package com.dtrLogistic.dto.quote;

import com.dtrLogistic.entity.QuoteStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class QuoteResponse {

    private Long quoteId;

    private Long customerId;

    private String pickupLocation;

    private String deliveryLocation;

    private String cargoType;

    private BigDecimal weight;

    private String vehicleCategory;

    private String bodyType;

    private String containerSize;

    private LocalDate pickupDate;

    private BigDecimal quotedPrice;

    private QuoteStatus status;

    private LocalDateTime validUntil;

    private String rejectionReason;

    private LocalDateTime createdAt;

    private int numberofVehicle;

    public QuoteResponse(
            Long quoteId,
            Long customerId,
            String pickupLocation,
            String deliveryLocation,
            String cargoType,
            BigDecimal weight,
            String vehicleCategory,
            String bodyType,
            String containerSize,
            LocalDate pickupDate,
            BigDecimal quotedPrice,
            QuoteStatus status,
            LocalDateTime validUntil,
            String rejectionReason,
            LocalDateTime createdAt,
        int numberofVehicle) {

        this.quoteId = quoteId;
        this.customerId = customerId;
        this.pickupLocation = pickupLocation;
        this.deliveryLocation = deliveryLocation;
        this.cargoType = cargoType;
        this.weight = weight;
        this.vehicleCategory = vehicleCategory;
        this.bodyType = bodyType;
        this.containerSize = containerSize;
        this.pickupDate = pickupDate;
        this.quotedPrice = quotedPrice;
        this.status = status;
        this.validUntil = validUntil;
        this.rejectionReason = rejectionReason;
        this.createdAt = createdAt;
        this.numberofVehicle = numberofVehicle;
    }

    public Long getQuoteId() {
        return quoteId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public String getCargoType() {
        return cargoType;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public String getVehicleCategory() {
        return vehicleCategory;
    }

    public String getBodyType() {
        return bodyType;
    }

    public String getContainerSize() {
        return containerSize;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public BigDecimal getQuotedPrice() {
        return quotedPrice;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public LocalDateTime getValidUntil() {
        return validUntil;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getNumberofVehicle(){
        return numberofVehicle;
    }

    public void setNumberofVehicle(int numberofVehicle){
        this.numberofVehicle = numberofVehicle;
    }
}
