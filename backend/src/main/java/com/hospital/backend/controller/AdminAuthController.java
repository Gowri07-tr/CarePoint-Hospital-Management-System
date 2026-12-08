package com.hospital.backend.controller;

import com.hospital.backend.service.AdminAuthService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
        "http://localhost:4200",
        "https://care-point-hospital-management-syst.vercel.app"
}, allowCredentials = "true")
public class AdminAuthController {

    private final AdminAuthService authService;

    public AdminAuthController(AdminAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> credentials,
            HttpSession session) {

        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || password == null ||
                !authService.login(email, password)) {
            System.out.println("ADMIN LOGIN FAILED");
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid email or password"));
        }

        System.out.println("LOGIN VALIDATED");

        session.setAttribute("adminAuthenticated", true);

        System.out.println("ADMIN SESSION CREATED: " + session.getId());

        return ResponseEntity.ok(
                Map.of("message", "Login successful"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/check")
    public ResponseEntity<?> checkLogin(HttpSession session) {

        boolean authenticated = Boolean.TRUE.equals(
                session.getAttribute("adminAuthenticated"));

        System.out.println("ADMIN SESSION CHECK: " + authenticated);

        return ResponseEntity.ok(
                Map.of("authenticated", authenticated));
    }
}