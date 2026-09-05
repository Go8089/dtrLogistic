package com.dtrLogistic.service;

import com.dtrLogistic.dto.customer.CreateCustomerProfileRequest;
import com.dtrLogistic.dto.customer.CustomerProfileResponse;
import com.dtrLogistic.dto.customer.UpdateCustomerProfileRequest;
import com.dtrLogistic.entity.CustomerProfile;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.repository.CustomerProfileRepository;
import com.dtrLogistic.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository profileRepository;
    private final UserRepository userRepository;

    public CustomerProfileService(
            CustomerProfileRepository profileRepository,
            UserRepository userRepository) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CustomerProfileResponse createProfile(
            String email,
            CreateCustomerProfileRequest request) {

        User user = getCustomer(email);

        if (profileRepository.existsByUser(user)) {
            throw new IllegalArgumentException(
                    "Customer profile already exists"
            );
        }

        CustomerProfile profile = new CustomerProfile();

        profile.setUser(user);
        profile.setFullName(request.getFullName().trim());
        profile.setProfilePhotoUrl(request.getProfilePhotoUrl());
        profile.setAddress(request.getAddress());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setPincode(request.getPincode());

        profileRepository.save(profile);

        return toResponse(profile);
    }

    @Transactional
    public CustomerProfileResponse getProfile(String email) {

        User user = getCustomer(email);

        CustomerProfile profile = profileRepository.findByUser(user)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer profile not found"
                        )
                );

        return toResponse(profile);
    }

    @Transactional
    public CustomerProfileResponse updateProfile(
            String email,
            UpdateCustomerProfileRequest request) {

        User user = getCustomer(email);

        CustomerProfile profile = profileRepository.findByUser(user)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer profile not found"
                        )
                );

        if (request.getFullName() != null) {
            profile.setFullName(request.getFullName().trim());
        }

        if (request.getProfilePhotoUrl() != null) {
            profile.setProfilePhotoUrl(request.getProfilePhotoUrl());
        }

        if (request.getAddress() != null) {
            profile.setAddress(request.getAddress());
        }

        if (request.getCity() != null) {
            profile.setCity(request.getCity());
        }

        if (request.getState() != null) {
            profile.setState(request.getState());
        }

        if (request.getPincode() != null) {
            profile.setPincode(request.getPincode());
        }

        profileRepository.save(profile);

        return toResponse(profile);
    }

    private User getCustomer(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found"
                        )
                );

        if (user.getRole() == null ||
                !user.getRole().name().equals("CUSTOMER")) {

            throw new IllegalArgumentException(
                    "Customer not found"
            );
        }

        return user;
    }

    private CustomerProfileResponse toResponse(
            CustomerProfile profile) {

        User user = profile.getUser();

        return new CustomerProfileResponse(
                profile.getId(),
                user.getId(),
                user.getEmail(),
                user.getPhoneNumber(),
                profile.getFullName(),
                profile.getProfilePhotoUrl(),
                profile.getAddress(),
                profile.getCity(),
                profile.getState(),
                profile.getPincode()
        );
    }
}