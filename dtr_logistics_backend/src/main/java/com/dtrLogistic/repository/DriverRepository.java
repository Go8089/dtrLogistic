package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Driver;
import com.dtrLogistic.entity.DriverStatus;
import com.dtrLogistic.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByPhone(String phone);

    Optional<Driver> findByLicenseNumber(String licenseNumber);

    List<Driver> findByStatus(DriverStatus status);

    boolean existsByPhone(String phone);

    boolean existsByLicenseNumber(String licenseNumber);

    Optional<Driver> findByUser(User user);

Optional<Driver> findByUserId(Long userId);

boolean existsByUser(User user);
}