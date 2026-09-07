package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Vehicle;
import com.dtrLogistic.entity.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByRegistrationNumber(
            String registrationNumber
    );

    List<Vehicle> findByStatus(VehicleStatus status);

    boolean existsByRegistrationNumber(
            String registrationNumber
    );
}