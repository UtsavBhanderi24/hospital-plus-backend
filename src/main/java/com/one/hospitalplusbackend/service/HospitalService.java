package com.one.hospitalplusbackend.service;

import com.one.hospitalplusbackend.dto.HospitalDto;
import com.one.hospitalplusbackend.entity.Hospital;
import com.one.hospitalplusbackend.enums.UserRole;
import com.one.hospitalplusbackend.exception.ResourceNotFoundException;
import com.one.hospitalplusbackend.repository.HospitalRepository;
import com.one.hospitalplusbackend.util.AppUtil;
import com.one.hospitalplusbackend.util.IdGeneratorUtil;
import com.one.hospitalplusbackend.util.ImageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String UPLOAD_BASE_DIR = "uploads/hospitals";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HospitalDto.Response createHospital(
            String masterAdminId,
            String name,
            String ownerName,
            String registrationNumber,
            String gstNumber,
            String phoneNumber,
            String email,
            String password,
            Integer bedCapacity,
            String country,
            String state,
            String city,
            String area,
            String zipcode,
            String address,
            String specialities,
            String operationalStatus,
            MultipartFile image
    ) {
        String normalizedEmail = AppUtil.normalizeEmail(email);

        if (hospitalRepository.existsByEmail(normalizedEmail)) {
            throw new RuntimeException("Hospital email already registered");
        }

        if (hospitalRepository.existsByPhoneNumber(phoneNumber)) {
            throw new RuntimeException("Hospital phone number already registered");
        }

        if (hospitalRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new RuntimeException("Registration number already registered");
        }

        Hospital hospital = Hospital.builder()
                .hospitalId("TEMP")
                .createdByMasterAdminId(masterAdminId)
                .name(name)
                .ownerName(ownerName)
                .registrationNumber(registrationNumber)
                .gstNumber(gstNumber)
                .phoneNumber(phoneNumber)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(password))
                .bedCapacity(bedCapacity)
                .country(country)
                .state(state)
                .city(city)
                .area(area)
                .zipcode(zipcode)
                .address(address)
                .specialities(specialities)
                .operationalStatus(normalizeOperationalStatus(operationalStatus))
                .isActive("ACTIVE".equalsIgnoreCase(normalizeOperationalStatus(operationalStatus)))
                .isVerified(true)
                .build();

        Hospital saved = hospitalRepository.save(hospital);

        saved.setHospitalId(
                IdGeneratorUtil.generateHospitalId(
                        saved.getName(),
                        saved.getCity(),
                        saved.getId()
                )
        );

        if (image != null && !image.isEmpty()) {
            saved.setImagePath(saveHospitalImage(saved.getHospitalId(), image));
        }

        return map(hospitalRepository.save(saved));
    }

    public List<HospitalDto.Response> listHospitals(String masterAdminId) {
        return hospitalRepository
                .findByCreatedByMasterAdminIdAndDeletedDateIsNull(masterAdminId)
                .stream()
                .map(this::map)
                .toList();
    }

    public HospitalDto.Response getHospital(String hospitalId) {
        return map(findHospital(hospitalId));
    }

    public HospitalDto.Response updateHospital(
            String hospitalId,
            String name,
            String ownerName,
            String registrationNumber,
            String gstNumber,
            String phoneNumber,
            String email,
            String password,
            Integer bedCapacity,
            String country,
            String state,
            String city,
            String area,
            String zipcode,
            String address,
            String specialities,
            String operationalStatus,
            MultipartFile image
    ) {
        Hospital hospital = findHospital(hospitalId);

        if (name != null && !name.isBlank()) {
            hospital.setName(name);
        }

        if (ownerName != null && !ownerName.isBlank()) {
            hospital.setOwnerName(ownerName);
        }

        if (registrationNumber != null && !registrationNumber.isBlank()) {
            hospital.setRegistrationNumber(registrationNumber);
        }

        if (gstNumber != null) {
            hospital.setGstNumber(gstNumber);
        }

        if (phoneNumber != null && !phoneNumber.isBlank()) {
            if (!phoneNumber.equals(hospital.getPhoneNumber())
                    && hospitalRepository.existsByPhoneNumber(phoneNumber)) {
                throw new RuntimeException("Hospital phone number already registered");
            }
            hospital.setPhoneNumber(phoneNumber);
        }

        if (email != null && !email.isBlank()) {
            String normalizedEmail = AppUtil.normalizeEmail(email);

            if (!normalizedEmail.equals(hospital.getEmail())
                    && hospitalRepository.existsByEmail(normalizedEmail)) {
                throw new RuntimeException("Hospital email already registered");
            }

            hospital.setEmail(normalizedEmail);
        }

        if (password != null && !password.isBlank()) {
            hospital.setPassword(passwordEncoder.encode(password));
        }

        if (bedCapacity != null) {
            hospital.setBedCapacity(bedCapacity);
        }

        if (country != null && !country.isBlank()) {
            hospital.setCountry(country);
        }

        if (state != null && !state.isBlank()) {
            hospital.setState(state);
        }

        if (city != null && !city.isBlank()) {
            hospital.setCity(city);
        }

        if (area != null) {
            hospital.setArea(area);
        }

        if (zipcode != null && !zipcode.isBlank()) {
            hospital.setZipcode(zipcode);
        }

        if (address != null && !address.isBlank()) {
            hospital.setAddress(address);
        }

        if (specialities != null && !specialities.isBlank()) {
            hospital.setSpecialities(specialities);
        }

        if (operationalStatus != null && !operationalStatus.isBlank()) {
            String status = normalizeOperationalStatus(operationalStatus);
            hospital.setOperationalStatus(status);
            hospital.setIsActive("ACTIVE".equals(status));
        }

        if (image != null && !image.isEmpty()) {
            hospital.setImagePath(saveHospitalImage(hospital.getHospitalId(), image));
        }

        return map(hospitalRepository.save(hospital));
    }

    public void deleteHospital(String hospitalId) {
        Hospital hospital = findHospital(hospitalId);

        hospital.setIsActive(false);
        hospital.setOperationalStatus("INACTIVE");
        hospital.setDeletedDate(LocalDateTime.now());

        hospitalRepository.save(hospital);
    }

    public List<HospitalDto.SearchResponse> searchHospitals(String keyword) {
        String safeKeyword = keyword == null ? "" : keyword.trim();

        return hospitalRepository.searchHospitals(safeKeyword)
                .stream()
                .map(this::mapSearch)
                .toList();
    }

    private Hospital findHospital(String hospitalId) {
        return hospitalRepository.findByHospitalIdAndDeletedDateIsNull(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found"));
    }

    private String saveHospitalImage(String hospitalId, MultipartFile image) {
        validateImage(image);

        try {
            Path uploadDir = Paths.get(
                    UPLOAD_BASE_DIR,
                    hospitalId
            );

            Files.createDirectories(uploadDir);

            String fileName = hospitalId + ".png";
            Path filePath = uploadDir.resolve(fileName);

            byte[] compressedImage = ImageUtil.compressImageToPng(image);

            Files.write(
                    filePath,
                    compressedImage,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            return "/" + filePath.toString().replace("\\", "/");

        } catch (IOException ex) {
            throw new RuntimeException("Failed to upload hospital image");
        }
    }

    private void validateImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return;
        }

        String contentType = image.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image files are allowed");
        }
    }

    private String normalizeOperationalStatus(String operationalStatus) {
        if (operationalStatus == null || operationalStatus.isBlank()) {
            return "ACTIVE";
        }

        return operationalStatus.trim().toUpperCase();
    }

    private HospitalDto.Response map(Hospital hospital) {
        return HospitalDto.Response.builder()
                .hospitalId(hospital.getHospitalId())
                .role(UserRole.ADMIN.name())
                .createdByMasterAdminId(hospital.getCreatedByMasterAdminId())
                .name(hospital.getName())
                .ownerName(hospital.getOwnerName())
                .registrationNumber(hospital.getRegistrationNumber())
                .gstNumber(hospital.getGstNumber())
                .country(hospital.getCountry())
                .state(hospital.getState())
                .city(hospital.getCity())
                .area(hospital.getArea())
                .zipcode(hospital.getZipcode())
                .address(hospital.getAddress())
                .phoneNumber(hospital.getPhoneNumber())
                .email(hospital.getEmail())
                .bedCapacity(hospital.getBedCapacity())
                .specialities(hospital.getSpecialities())
                .operationalStatus(hospital.getOperationalStatus())
                .imagePath(hospital.getImagePath())
                .isActive(hospital.getIsActive())
                .isVerified(hospital.getIsVerified())
                .lastLoginDate(format(hospital.getLastLoginDate()))
                .lastActiveAt(format(hospital.getLastActiveAt()))
                .lastActiveAgo(AppUtil.timeAgo(hospital.getLastActiveAt()))
                .createdDate(format(hospital.getCreatedDate()))
                .updatedDate(format(hospital.getUpdatedDate()))
                .build();
    }

    private HospitalDto.SearchResponse mapSearch(Hospital hospital) {
        return HospitalDto.SearchResponse.builder()
                .hospitalId(hospital.getHospitalId())
                .name(hospital.getName())
                .ownerName(hospital.getOwnerName())
                .registrationNumber(hospital.getRegistrationNumber())
                .phoneNumber(hospital.getPhoneNumber())
                .email(hospital.getEmail())
                .country(hospital.getCountry())
                .city(hospital.getCity())
                .state(hospital.getState())
                .specialities(hospital.getSpecialities())
                .operationalStatus(hospital.getOperationalStatus())
                .imagePath(hospital.getImagePath())
                .build();
    }

    private String format(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(FORMATTER);
    }
}