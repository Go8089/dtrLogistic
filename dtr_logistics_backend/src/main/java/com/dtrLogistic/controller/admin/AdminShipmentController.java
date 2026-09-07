package com.dtrLogistic.controller.admin;

import com.dtrLogistic.dto.shipment.AssignShipmentRequest;
import com.dtrLogistic.dto.shipment.ShipmentResponse;
import com.dtrLogistic.dto.shipment.UpdateShipmentStatusRequest;
import com.dtrLogistic.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/shipments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminShipmentController {

    private final ShipmentService shipmentService;

    public AdminShipmentController(
            ShipmentService shipmentService) {

        this.shipmentService = shipmentService;
    }

    @GetMapping
    public ResponseEntity<List<ShipmentResponse>> getAllShipments() {

        return ResponseEntity.ok(
                shipmentService.getAllShipments()
        );
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ShipmentResponse> getShipment(
            @PathVariable Long shipmentId) {

        return ResponseEntity.ok(
                shipmentService.getShipmentById(shipmentId)
        );
    }

    @PutMapping("/{shipmentId}/status")
    public ResponseEntity<ShipmentResponse> updateStatus(
            @PathVariable Long shipmentId,
            @Valid @RequestBody UpdateShipmentStatusRequest request) {

        return ResponseEntity.ok(
                shipmentService.updateStatus(
                        shipmentId,
                        request.getStatus()
                )
        );
    }

    @PutMapping("/{shipmentId}/assign")
public ResponseEntity<ShipmentResponse> assignVehicleAndDriver(
        @PathVariable Long shipmentId,
        @Valid @RequestBody AssignShipmentRequest request) {

    return ResponseEntity.ok(
            shipmentService.assignVehicleAndDriver(
                    shipmentId,
                    request.getVehicleId(),
                    request.getDriverId()
            )
    );
}
}