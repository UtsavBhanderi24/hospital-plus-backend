package com.one.hospitalplusbackend.controller;

import com.one.hospitalplusbackend.dto.ApiResponse;
import com.one.hospitalplusbackend.dto.HospitalDto;
//import com.one.hospitalplusbackend.dto.MasterAdminDto;
import com.one.hospitalplusbackend.security.JwtService;
import com.one.hospitalplusbackend.service.HospitalService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/master-admin")
@RequiredArgsConstructor
@Validated
@Tag(name = "Hospital Management APIs")
public class HospitalController {

    private final HospitalService hospitalService;
    private final JwtService jwtService;

    @PostMapping(value = "/hospitals", consumes = "multipart/form-data")
    public ApiResponse<HospitalDto.Response> createHospital(
            HttpServletRequest servletRequest,

            @RequestParam @NotBlank(message = "Hospital name is required") String name,
            @RequestParam @NotBlank(message = "Owner name is required") String ownerName,
            @RequestParam @NotBlank(message = "Registration number is required") String registrationNumber,

            @RequestParam(required = false) String gstNumber,

            @RequestParam @NotBlank(message = "Phone number is required") String phoneNumber,
            @RequestParam @Email(message = "Invalid email") @NotBlank(message = "Email is required") String email,
            @RequestParam @NotBlank(message = "Password is required") String password,

            @RequestParam @NotNull(message = "Bed capacity is required") Integer bedCapacity,

            @RequestParam @NotBlank(message = "State is required") String state,
            @RequestParam @NotBlank(message = "City is required") String city,

            @RequestParam(required = false) String area,
            @RequestParam(required = false) String zipcode,

            @RequestParam @NotBlank(message = "Address is required") String address,
            @RequestParam @NotBlank(message = "Specialities are required") String specialities,
            @RequestParam @NotBlank(message = "Operational status is required") String operationalStatus,

            @RequestParam MultipartFile image
    ) {
        String masterAdminId = getLoggedInId(servletRequest);

        return ApiResponse.success(
                "Hospital registered successfully",
                hospitalService.createHospital(
                        masterAdminId,
                        name,
                        ownerName,
                        registrationNumber,
                        gstNumber,
                        phoneNumber,
                        email,
                        password,
                        bedCapacity,
                        state,
                        city,
                        area,
                        zipcode,
                        address,
                        specialities,
                        operationalStatus,
                        image
                )
        );
    }

    @GetMapping("/hospitals")
    public ApiResponse<List<HospitalDto.Response>> listHospitals(
            HttpServletRequest servletRequest
    ) {
        String masterAdminId = getLoggedInId(servletRequest);

        return ApiResponse.success(
                "Hospitals fetched successfully",
                hospitalService.listHospitals(masterAdminId)
        );
    }

    @GetMapping("/hospitals/{hospitalId}")
    public ApiResponse<HospitalDto.Response> getHospital(
            @PathVariable String hospitalId
    ) {
        return ApiResponse.success(
                "Hospital fetched successfully",
                hospitalService.getHospital(hospitalId)
        );
    }

    @PutMapping(value = "/hospitals/{hospitalId}", consumes = "multipart/form-data")
    public ApiResponse<HospitalDto.Response> updateHospital(
            @PathVariable String hospitalId,

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String ownerName,
            @RequestParam(required = false) String registrationNumber,
            @RequestParam(required = false) String gstNumber,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) Integer bedCapacity,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String zipcode,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String specialities,
            @RequestParam(required = false) String operationalStatus,
            @RequestParam(required = false) MultipartFile image
    ) {
        return ApiResponse.success(
                "Hospital updated successfully",
                hospitalService.updateHospital(
                        hospitalId,
                        name,
                        ownerName,
                        registrationNumber,
                        gstNumber,
                        phoneNumber,
                        email,
                        password,
                        bedCapacity,
                        state,
                        city,
                        area,
                        zipcode,
                        address,
                        specialities,
                        operationalStatus,
                        image
                )
        );
    }

    @DeleteMapping("/hospitals/{hospitalId}")
    public ApiResponse<Object> deleteHospital(
            @PathVariable String hospitalId
    ) {
        hospitalService.deleteHospital(hospitalId);
        return ApiResponse.success("Hospital deleted successfully");
    }

    @GetMapping("/hospitals/search")
    public ApiResponse<List<HospitalDto.SearchResponse>> searchHospitals(
            @RequestParam String keyword
    ) {
        return ApiResponse.success(
                "Hospital search completed successfully",
                hospitalService.searchHospitals(keyword)
        );
    }

    @GetMapping("/search")
    public ApiResponse<Map<String, Object>> masterSearch(
            @RequestParam String keyword
    ) {
        return ApiResponse.success(
                "Master search completed successfully",
                Map.of("hospitals", hospitalService.searchHospitals(keyword))
        );
    }

//    @PostMapping("/hospitals/private-login")
//    public ApiResponse<MasterAdminDto.AuthResponse> privateAdminLogin(
//            @RequestBody HospitalDto.LoginRequest request
//    ) {
//        return ApiResponse.success(
//                "Hospital admin private login successful",
//                hospitalService.privateAdminLogin(request)
//        );
//    }

    private String getLoggedInId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Access token is required");
        }

        String token = authHeader.substring(7);
        return jwtService.extractId(token);
    }
}