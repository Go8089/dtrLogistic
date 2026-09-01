package com.dtrLogistic.controller;

import com.dtrLogistic.dto.auth.CustomerRegistrationRequest;
import com.dtrLogistic.dto.auth.CustomerRegistrationResponse;
import com.dtrLogistic.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/customer")
public class CustomerAuthController {

    private final CustomerService customerService;

    public CustomerAuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/register")
public ResponseEntity<CustomerRegistrationResponse> register(
        @Valid @RequestBody CustomerRegistrationRequest request
) {

    CustomerRegistrationResponse response =
            customerService.register(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
}

    public record RegistrationResponse(
            Long id,
            String email,
            String phoneNumber,
            String role
    ) {
    }
}