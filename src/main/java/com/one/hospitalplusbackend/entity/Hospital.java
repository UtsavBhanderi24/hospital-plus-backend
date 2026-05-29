package com.one.hospitalplusbackend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "hospitals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hospital_id", nullable = false, unique = true, length = 80)
    private String hospitalId;

    @Column(name = "created_by_master_admin_id", nullable = false, length = 50)
    private String createdByMasterAdminId;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(name = "owner_name", nullable = false, length = 150)
    private String ownerName;

    @Column(name = "registration_number", nullable = false, unique = true, length = 100)
    private String registrationNumber;

    @Column(name = "gst_number", length = 50)
    private String gstNumber;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(length = 150)
    private String area;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(length = 20)
    private String zipcode;

    @Column(nullable = false, length = 1000)
    private String address;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "bed_capacity", nullable = false)
    private Integer bedCapacity;

    @Column(nullable = false, length = 1000)
    private String specialities;

    @Column(name = "operational_status", nullable = false, length = 50)
    private String operationalStatus;

    @Column(name = "image_path", length = 500)
    private String imagePath;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "is_verified")
    private Boolean isVerified;

    @Column(name = "last_login_date")
    private LocalDateTime lastLoginDate;

    @Column(name = "last_active_at")
    private LocalDateTime lastActiveAt;

    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @Column(name = "deleted_date")
    private LocalDateTime deletedDate;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();

        this.createdDate = now;
        this.updatedDate = now;
        this.lastActiveAt = now;

        if (this.isActive == null) {
            this.isActive = true;
        }

        if (this.isVerified == null) {
            this.isVerified = true;
        }

        if (this.operationalStatus == null || this.operationalStatus.isBlank()) {
            this.operationalStatus = "ACTIVE";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedDate = LocalDateTime.now();
        this.lastActiveAt = LocalDateTime.now();
    }
}