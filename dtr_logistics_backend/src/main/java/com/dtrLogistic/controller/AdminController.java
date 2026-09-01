package com.dtrLogistic.controller;

import com.dtrLogistic.dto.admin.AdminResponse;
import com.dtrLogistic.dto.admin.CreateAdminRequest;
import com.dtrLogistic.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(
            AdminService adminService
    ) {
        this.adminService = adminService;
    }

    @PostMapping("/admins")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminResponse> createAdmin(
            @Valid @RequestBody
            CreateAdminRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        adminService.createAdmin(request)
                );
    }

    @GetMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> test() {

        return ResponseEntity.ok(
                "Admin authorization is working"
        );
    }
}