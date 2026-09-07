package com.dtrLogistic.dto.quote;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateQuoteRequest {

    @NotBlank
    @Size(max = 500)
    private String pickupLocation;

    @NotBlank
    @Size(max = 500)
    private String deliveryLocation;

    @NotBlank
    @Size(max = 150)
    private String cargoType;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal weight;

    @NotNull 
    @Size(max = 100)
    private int numberofVehicle;

    @NotBlank
    @Size(max = 100)
    private String vehicleCategory;

    @NotBlank
    @Size(max = 100)
    private String bodyType;

    @NotBlank
    @Size(max = 100)
    private String containerSize;

    @NotNull
    private LocalDate pickupDate;

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getCargoType() {
        return cargoType;
    }

    public void setCargoType(String cargoType) {
        this.cargoType = cargoType;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public String getVehicleCategory() {
        return vehicleCategory;
    }

    public void setVehicleCategory(String vehicleCategory) {
        this.vehicleCategory = vehicleCategory;
    }

    public String getBodyType() {
        return bodyType;
    }

    public void setBodyType(String bodyType) {
        this.bodyType = bodyType;
    }

    public String getContainerSize() {
        return containerSize;
    }

    public void setContainerSize(String containerSize) {
        this.containerSize = containerSize;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(LocalDate pickupDate) {
        this.pickupDate = pickupDate;
    }

    public void setNumberofVehicle(int numberofVehicle){
        this.numberofVehicle = numberofVehicle;
    }

    public int getNumberofVehicle(){
        return numberofVehicle;
    }
}