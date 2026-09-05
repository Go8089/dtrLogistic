package com.dtrLogistic.controller;

import com.dtrLogistic.dto.customer.CreateCustomerProfileRequest;
import com.dtrLogistic.dto.customer.CustomerProfileResponse;
import com.dtrLogistic.dto.customer.UpdateCustomerProfileRequest;
import com.dtrLogistic.service.CustomerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/profile")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerProfileController {

    private final CustomerProfileService profileService;

    public CustomerProfileController(
            CustomerProfileService profileService) {

        this.profileService = profileService;
    }

    @PostMapping
    public ResponseEntity<CustomerProfileResponse> createProfile(
            Authentication authentication,
            @Valid @RequestBody CreateCustomerProfileRequest request) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                profileService.createProfile(email, request)
        );
    }

    @GetMapping
    public ResponseEntity<CustomerProfileResponse> getProfile(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                profileService.getProfile(email)
        );
    }

    @PutMapping
    public ResponseEntity<CustomerProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateCustomerProfileRequest request) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                profileService.updateProfile(email, request)
        );
    }
}