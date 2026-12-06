package com.hospital.backend;

import com.hospital.backend.service.AdminAuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminDataInitializer implements CommandLineRunner {

    private final AdminAuthService adminAuthService;

    public AdminDataInitializer(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @Override
    public void run(String... args) {
        adminAuthService.createDefaultAdmin();
        System.out.println("CarePoint admin account initialized.");
    }
}