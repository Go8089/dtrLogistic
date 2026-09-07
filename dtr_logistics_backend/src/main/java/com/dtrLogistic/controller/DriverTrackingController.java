package com.dtrLogistic.controller;

import com.dtrLogistic.dto.tracking.DriverLocationRequest;
import com.dtrLogistic.service.DriverTrackingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
@RestController
@RequestMapping("/api/driver/tracking")
@PreAuthorize("hasRole('DRIVER')")
public class DriverTrackingController {

    private final DriverTrackingService driverTrackingService;

    public DriverTrackingController(
            DriverTrackingService driverTrackingService) {
        this.driverTrackingService = driverTrackingService;
    }

    @PostMapping("/{shipmentId}/location")
    public ResponseEntity<Void> recordLocation(
            Authentication authentication,
            @PathVariable Long shipmentId,
            @Valid @RequestBody DriverLocationRequest request) {

        driverTrackingService.recordLocation(
                authentication.getName(),
                shipmentId,
                request
        );

        return ResponseEntity.ok().build();
    }
}