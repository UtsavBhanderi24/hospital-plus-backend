package com.one.hospitalplusbackend.controller;

import com.one.hospitalplusbackend.dto.ApiResponse;
import com.one.hospitalplusbackend.dto.MasterAdminDto;
import com.one.hospitalplusbackend.service.MasterAdminService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/master-admin")
@RequiredArgsConstructor
@Tag(name = "Master Admin APIs")
public class MasterAdminController {

    private final MasterAdminService masterAdminService;

    @PostMapping("/register")
    public ApiResponse<MasterAdminDto.Response> register(
            @Valid @RequestBody MasterAdminDto.RegisterRequest request
    ) {
        return ApiResponse.success(
                "Master admin registered successfully. Please login to continue.",
                masterAdminService.register(request)
        );
    }

    @PostMapping("/login")
    public ApiResponse<MasterAdminDto.AuthResponse> login(
            @Valid @RequestBody MasterAdminDto.LoginRequest request
    ) {
        return ApiResponse.success(
                "Master admin login successful",
                masterAdminService.login(request)
        );
    }

    @PostMapping("/refresh-token")
    public ApiResponse<MasterAdminDto.AuthResponse> refreshToken(
            @Valid @RequestBody MasterAdminDto.RefreshTokenRequest request
    ) {
        return ApiResponse.success(
                "Access token refreshed successfully",
                masterAdminService.refreshToken(request)
        );
    }

    @PutMapping("/update-password")
    public ApiResponse<Object> updatePassword(
            @Valid @RequestBody MasterAdminDto.UpdatePasswordRequest request
    ) {
        masterAdminService.updatePassword(request);
        return ApiResponse.success("Password updated successfully");
    }

    @PostMapping("/logout")
    public ApiResponse<Object> logout(
            @RequestBody MasterAdminDto.RefreshTokenRequest request
    ) {
        masterAdminService.logout(request);
        return ApiResponse.success("Logout successful");
    }
}