package com.one.hospitalplusbackend.repository;

import com.one.hospitalplusbackend.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {

    Optional<Hospital> findByEmail(String email);

    Optional<Hospital> findByPhoneNumber(String phoneNumber);

    Optional<Hospital> findByHospitalIdAndDeletedDateIsNull(String hospitalId);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    List<Hospital> findByDeletedDateIsNull();

    List<Hospital> findByCreatedByMasterAdminIdAndDeletedDateIsNull(String masterAdminId);

    @Query("""
            SELECT h FROM Hospital h
            WHERE h.deletedDate IS NULL
            AND (
                LOWER(h.hospitalId) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.ownerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.registrationNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.city) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.state) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.specialities) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(h.operationalStatus) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    List<Hospital> searchHospitals(String keyword);
}