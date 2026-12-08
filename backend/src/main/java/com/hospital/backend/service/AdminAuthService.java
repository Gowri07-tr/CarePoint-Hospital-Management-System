package com.hospital.backend.service;

import com.hospital.backend.entity.Admin;
import com.hospital.backend.repository.AdminRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAuthService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void createDefaultAdmin() {
        String email = "admin@carepoint.com";
        String initialPassword = System.getenv("CAREPOINT_ADMIN_PASSWORD");

        if (initialPassword == null || initialPassword.isBlank()) {
            System.out.println("CAREPOINT_ADMIN_PASSWORD is not configured.");
            return;
        }

        Admin admin = adminRepository.findByEmail(email)
                .orElseGet(Admin::new);

        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(initialPassword));

        adminRepository.save(admin);

        System.out.println("CarePoint admin account created/updated.");
    }

    public boolean login(String email, String password) {

        System.out.println("ADMIN LOGIN ATTEMPT: " + email);

        return adminRepository.findByEmail(email)
                .map(admin -> {
                    boolean valid = passwordEncoder.matches(password, admin.getPassword());
                    System.out.println("ADMIN PASSWORD MATCH: " + valid);
                    return valid;
                })
                .orElseGet(() -> {
                    System.out.println("ADMIN EMAIL NOT FOUND");
                    return false;
                });
    }
}