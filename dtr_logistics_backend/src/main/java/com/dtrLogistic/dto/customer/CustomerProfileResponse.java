package com.dtrLogistic.dto.customer;

public class CustomerProfileResponse {

    private Long profileId;
    private Long userId;
    private String email;
    private String phone;
    private String fullName;
    private String profilePhotoUrl;
    private String address;
    private String city;
    private String state;
    private String pincode;

    public CustomerProfileResponse(
            Long profileId,
            Long userId,
            String email,
            String phone,
            String fullName,
            String profilePhotoUrl,
            String address,
            String city,
            String state,
            String pincode) {

        this.profileId = profileId;
        this.userId = userId;
        this.email = email;
        this.phone = phone;
        this.fullName = fullName;
        this.profilePhotoUrl = profilePhotoUrl;
        this.address = address;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
    }

    public Long getProfileId() {
        return profileId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getFullName() {
        return fullName;
    }

    public String getProfilePhotoUrl() {
        return profilePhotoUrl;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }
}