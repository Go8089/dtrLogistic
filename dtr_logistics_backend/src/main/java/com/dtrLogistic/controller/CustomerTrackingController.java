package com.dtrLogistic.controller;

import com.dtrLogistic.dto.tracking.CustomerTrackingResponse;
import com.dtrLogistic.dto.tracking.TrackingLocationResponse;
import com.dtrLogistic.service.CustomerTrackingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/tracking")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerTrackingController {

    private final CustomerTrackingService trackingService;

    public CustomerTrackingController(
            CustomerTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/{shipmentId}/latest")
    public ResponseEntity<TrackingLocationResponse> getLatestLocation(
            Authentication authentication,
            @PathVariable Long shipmentId) {

        return ResponseEntity.ok(
                trackingService.getLatestLocation(
                        authentication.getName(),
                        shipmentId
                )
        );
    }

    @GetMapping("/{shipmentId}/history")
    public ResponseEntity<List<TrackingLocationResponse>> getLocationHistory(
            Authentication authentication,
            @PathVariable Long shipmentId) {

        return ResponseEntity.ok(
                trackingService.getLocationHistory(
                        authentication.getName(),
                        shipmentId
                )
        );
    }

    @GetMapping("/{shipmentId}")
public ResponseEntity<CustomerTrackingResponse> getTracking(
        Authentication authentication,
        @PathVariable Long shipmentId
) {
    return ResponseEntity.ok(
            trackingService.getTracking(
                    authentication.getName(),
                    shipmentId
            )
    );
}
}