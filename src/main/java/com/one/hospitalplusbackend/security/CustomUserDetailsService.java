package com.one.hospitalplusbackend.security;

import com.one.hospitalplusbackend.entity.Hospital;
import com.one.hospitalplusbackend.entity.MasterAdmin;
import com.one.hospitalplusbackend.repository.HospitalRepository;
import com.one.hospitalplusbackend.repository.MasterAdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final MasterAdminRepository masterAdminRepository;
    private final HospitalRepository hospitalRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {

        return masterAdminRepository.findByEmail(email)
                .<UserDetails>map(masterAdmin -> buildUser(masterAdmin.getEmail(), masterAdmin.getPassword(), "MASTER_ADMIN"))
                .orElseGet(() -> {
                    Hospital hospital = hospitalRepository.findByEmail(email)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

                    return buildUser(hospital.getEmail(), hospital.getPassword(), "ADMIN");
                });
    }

    private UserDetails buildUser(String email, String password, String role) {
        return new org.springframework.security.core.userdetails.User(
                email,
                password,
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }
}