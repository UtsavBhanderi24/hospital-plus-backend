package com.one.hospitalplusbackend.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class HospitalDto {

    @Getter
    @Setter
    public static class LoginRequest {

        @NotBlank(message = "Phone number is required")
        private String phoneNumber;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private String hospitalId;
        private String role;
        private String createdByMasterAdminId;

        private String name;
        private String ownerName;
        private String registrationNumber;
        private String gstNumber;

        private String country;
        private String state;
        private String city;
        private String area;
        private String zipcode;
        private String address;

        private String phoneNumber;
        private String email;

        private Integer bedCapacity;
        private String specialities;
        private String operationalStatus;

        private String imagePath;

        private Boolean isActive;
        private Boolean isVerified;

        private String lastLoginDate;
        private String lastActiveAt;
        private String lastActiveAgo;

        private String createdDate;
        private String updatedDate;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchResponse {

        private String hospitalId;
        private String name;
        private String ownerName;
        private String registrationNumber;
        private String phoneNumber;
        private String email;
        private String country;
        private String city;
        private String state;
        private String specialities;
        private String operationalStatus;
        private String imagePath;
    }
}