package com.dtrLogistic.controller;

import com.dtrLogistic.dto.shipment.ShipmentResponse;
import com.dtrLogistic.service.ShipmentService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/customer/shipments")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerShipmentController {

    private final ShipmentService shipmentService;

    public CustomerShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @GetMapping("/history")
    public ResponseEntity<List<ShipmentResponse>> getShipmentHistory(
            Authentication authentication) {

        return ResponseEntity.ok(
                shipmentService.getShipmentHistory(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ShipmentResponse> getShipment(
            Authentication authentication,
            @PathVariable @NotNull Long shipmentId) {

        return ResponseEntity.ok(
                shipmentService.getShipment(
                        authentication.getName(),
                        shipmentId
                )
        );
    }
}