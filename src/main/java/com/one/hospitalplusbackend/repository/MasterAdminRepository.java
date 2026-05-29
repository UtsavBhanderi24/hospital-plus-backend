package com.one.hospitalplusbackend.repository;

import com.one.hospitalplusbackend.entity.MasterAdmin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MasterAdminRepository extends JpaRepository<MasterAdmin, Long> {

    Optional<MasterAdmin> findByEmail(String email);

    Optional<MasterAdmin> findByMasterAdminId(String masterAdminId);

    boolean existsByEmail(String email);
}