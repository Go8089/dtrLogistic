package com.dtrLogistic.service;

import com.dtrLogistic.dto.driver.CreateDriverRequest;
import com.dtrLogistic.dto.driver.DriverResponse;
import com.dtrLogistic.entity.Driver;
import com.dtrLogistic.entity.DriverStatus;
import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.DriverRepository;
import com.dtrLogistic.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DriverService(
            DriverRepository driverRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.driverRepository = driverRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public DriverResponse createDriver(CreateDriverRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getPhone().trim();
        String licenseNumber = request.getLicenseNumber().trim();

        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        if (driverRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("Phone number already registered");
        }

        if (driverRepository.existsByLicenseNumber(licenseNumber)) {
            throw new IllegalArgumentException("License number already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.DRIVER);
        user.setEmailVerified(true);
        user.setPhoneVerified(true);
        user.setAccountEnabled(true);

        user = userRepository.save(user);

        Driver driver = new Driver();
        driver.setUser(user);
        driver.setFullName(request.getFullName().trim());
        driver.setPhone(phone);
        driver.setLicenseNumber(licenseNumber);
        driver.setStatus(DriverStatus.AVAILABLE);

        driver = driverRepository.save(driver);

        return toResponse(driver);
    }

    private DriverResponse toResponse(Driver driver) {

        DriverResponse response = new DriverResponse();

        response.setDriverId(driver.getId());
        response.setUserId(driver.getUser().getId());
        response.setEmail(driver.getUser().getEmail());
        response.setFullName(driver.getFullName());
        response.setPhone(driver.getPhone());
        response.setLicenseNumber(driver.getLicenseNumber());
        response.setStatus(driver.getStatus());

        return response;
    }
}
