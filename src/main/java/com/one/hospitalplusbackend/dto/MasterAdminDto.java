package com.one.hospitalplusbackend.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class MasterAdminDto {

    @Getter
    @Setter
    public static class RegisterRequest {

        @NotBlank(message = "Full name is required")
        private String fullName;

        @Email(message = "Invalid email")
        @NotBlank(message = "Email is required")
        private String email;

        @NotBlank(message = "Phone number is required")
        private String phoneNumber;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be minimum 6 characters")
        private String password;

        private String profileImage;
    }

    @Getter
    @Setter
    public static class LoginRequest {

        @Email(message = "Invalid email")
        @NotBlank(message = "Email is required")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Getter
    @Setter
    public static class UpdatePasswordRequest {

        @Email(message = "Invalid email")
        @NotBlank(message = "Email is required")
        private String email;

        @NotBlank(message = "New password is required")
        @Size(min = 6, message = "Password must be minimum 6 characters")
        private String newPassword;
    }

    @Getter
    @Setter
    public static class RefreshTokenRequest {

        @NotBlank(message = "Refresh token is required")
        private String refreshToken;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;
        private Object user;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String masterAdminId;
        private String role;
        private String fullName;
        private String email;
        private String phoneNumber;
        private Boolean isActive;
        private Boolean isVerified;
    }
}