package com.hospital.backend.controller;

import com.hospital.backend.service.GoogleCalendarOAuthService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

@RestController
public class GoogleCalendarController {

    private final GoogleCalendarOAuthService googleOAuthService;

    private static final String REDIRECT_URL = "https://care-point-hospital-management-syst.vercel.app/appointments";

    public GoogleCalendarController(
            GoogleCalendarOAuthService googleOAuthService) {
        this.googleOAuthService = googleOAuthService;
    }

    @GetMapping("/api/calendar/connect")
    public ResponseEntity<Void> connectGoogleCalendar(
            HttpSession session) {

        System.out.println("GOOGLE CALENDAR CONNECTION STARTED");

        String state = UUID.randomUUID().toString();

        session.setAttribute("googleOAuthState", state);

        System.out.println("OAuth state saved in session");

        String authorizationUrl = googleOAuthService.getAuthorizationUrl(state);

        System.out.println("Redirecting to Google authorization");

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authorizationUrl))
                .build();
    }

    @GetMapping("/login/oauth2/code/google")
    public ResponseEntity<Void> googleCallback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            HttpSession session) {

        System.out.println("GOOGLE OAUTH CALLBACK RECEIVED");

        if (error != null) {
            System.err.println("Google OAuth returned error: " + error);
            return redirect(REDIRECT_URL + "?calendar=error");
        }

        if (code == null || code.isBlank()) {
            System.err.println("Authorization code is missing");
            return redirect(REDIRECT_URL + "?calendar=error");
        }

        String savedState = (String) session.getAttribute("googleOAuthState");

        session.removeAttribute("googleOAuthState");

        if (savedState == null || !savedState.equals(state)) {
            System.err.println("OAuth state validation failed");
            return redirect(REDIRECT_URL + "?calendar=error");
        }

        System.out.println("OAuth state validated successfully");

        try {
            googleOAuthService.exchangeAuthorizationCode(code);

            System.out.println(
                    "GOOGLE CALENDAR CONNECTED SUCCESSFULLY");

            return redirect(REDIRECT_URL + "?calendar=connected");

        } catch (IOException | RuntimeException e) {

            System.err.println(
                    "GOOGLE CALENDAR CONNECTION FAILED");

            e.printStackTrace();

            return redirect(REDIRECT_URL + "?calendar=error");
        }
    }

    private ResponseEntity<Void> redirect(String url) {

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }
}