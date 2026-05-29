package com.one.hospitalplusbackend.service;

import com.one.hospitalplusbackend.dto.MasterAdminDto;
import com.one.hospitalplusbackend.entity.MasterAdmin;
import com.one.hospitalplusbackend.enums.UserRole;
import com.one.hospitalplusbackend.exception.ResourceNotFoundException;
import com.one.hospitalplusbackend.exception.UnauthorizedException;
import com.one.hospitalplusbackend.repository.MasterAdminRepository;
import com.one.hospitalplusbackend.security.JwtService;
import com.one.hospitalplusbackend.util.AppUtil;
import com.one.hospitalplusbackend.util.IdGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MasterAdminService {

    private final MasterAdminRepository masterAdminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public MasterAdminDto.Response register(MasterAdminDto.RegisterRequest request) {

        String email = AppUtil.normalizeEmail(request.getEmail());

        if (masterAdminRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }

        if (masterAdminRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        MasterAdmin masterAdmin = MasterAdmin.builder()
                .masterAdminId("TEMP")
                .fullName(request.getFullName())
                .email(email)
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .profileImage(request.getProfileImage())
                .isActive(true)
                .isVerified(true)
                .build();

        MasterAdmin saved = masterAdminRepository.save(masterAdmin);
        saved.setMasterAdminId(IdGeneratorUtil.generateMasterAdminId(saved.getId()));

        return map(masterAdminRepository.save(saved));
    }

    public MasterAdminDto.AuthResponse login(MasterAdminDto.LoginRequest request) {

        MasterAdmin masterAdmin = masterAdminRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new BadCredentialsException("Invalid phone number or password"));

        if (!Boolean.TRUE.equals(masterAdmin.getIsActive())) {
            throw new UnauthorizedException("Master admin is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), masterAdmin.getPassword())) {
            throw new BadCredentialsException("Invalid phone number or password");
        }

        masterAdmin.setLastLoginDate(LocalDateTime.now());
        masterAdminRepository.save(masterAdmin);

        return createAuthResponse(masterAdmin);
    }

    public MasterAdminDto.AuthResponse refreshToken(MasterAdminDto.RefreshTokenRequest request) {

        RefreshTokenService.TokenData tokenData = refreshTokenService.validate(request.getRefreshToken());

        if (!UserRole.MASTER_ADMIN.name().equals(tokenData.role())) {
            throw new UnauthorizedException("Invalid refresh token role");
        }

        MasterAdmin masterAdmin = masterAdminRepository.findByMasterAdminId(tokenData.userId())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        String accessToken = jwtService.generateAccessToken(
                masterAdmin.getMasterAdminId(),
                masterAdmin.getFullName(),
                masterAdmin.getEmail(),
                UserRole.MASTER_ADMIN
        );

        return MasterAdminDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(request.getRefreshToken())
                .tokenType("Bearer")
                .user(map(masterAdmin))
                .build();
    }

    public void updatePassword(MasterAdminDto.UpdatePasswordRequest request) {

        MasterAdmin masterAdmin = masterAdminRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Master admin phone number not found"));

        masterAdmin.setPassword(passwordEncoder.encode(request.getNewPassword()));
        masterAdminRepository.save(masterAdmin);
    }

    // Logout
    public void logout(MasterAdminDto.RefreshTokenRequest request) {
        refreshTokenService.delete(request.getRefreshToken());
    }

    private MasterAdminDto.AuthResponse createAuthResponse(MasterAdmin masterAdmin) {

        String accessToken = jwtService.generateAccessToken(
                masterAdmin.getMasterAdminId(),
                masterAdmin.getFullName(),
                masterAdmin.getEmail(),
                UserRole.MASTER_ADMIN
        );

        String refreshToken = refreshTokenService.createRefreshToken(
                masterAdmin.getMasterAdminId(),
                UserRole.MASTER_ADMIN.name()
        );

        return MasterAdminDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .user(map(masterAdmin))
                .build();
    }

    private MasterAdminDto.Response map(MasterAdmin masterAdmin) {
        return MasterAdminDto.Response.builder()
                .masterAdminId(masterAdmin.getMasterAdminId())
                .role(UserRole.MASTER_ADMIN.name())
                .fullName(masterAdmin.getFullName())
                .email(masterAdmin.getEmail())
                .phoneNumber(masterAdmin.getPhoneNumber())
                .isActive(masterAdmin.getIsActive())
                .isVerified(masterAdmin.getIsVerified())
                .build();
    }
}