package com.dtrLogistic.controller.admin;

import com.dtrLogistic.dto.driver.CreateDriverRequest;
import com.dtrLogistic.dto.driver.DriverResponse;
import com.dtrLogistic.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/drivers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDriverController {

    private final DriverService driverService;

    public AdminDriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(
            @Valid @RequestBody CreateDriverRequest request) {

        return ResponseEntity.ok(
                driverService.createDriver(request)
        );
    }
}