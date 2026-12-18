package com.hospital.backend.controller;

import com.hospital.backend.service.GoogleCalendarOAuthService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

@RestController
public class GoogleCalendarController {

    private final GoogleCalendarOAuthService googleOAuthService;

    public GoogleCalendarController(
            GoogleCalendarOAuthService googleOAuthService) {
        this.googleOAuthService = googleOAuthService;
    }

    @GetMapping("/api/calendar/connect")
    public ResponseEntity<Void> connectGoogleCalendar(HttpSession session) {

        String state = UUID.randomUUID().toString();
        session.setAttribute("googleOAuthState", state);

        String authorizationUrl = googleOAuthService.getAuthorizationUrl(state);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authorizationUrl))
                .build();
    }

    @GetMapping("/login/oauth2/code/google")
    public ResponseEntity<Void> googleCallback(
            String code,
            String state,
            HttpSession session) {

        String savedState = (String) session.getAttribute("googleOAuthState");

        session.removeAttribute("googleOAuthState");

        String redirectUrl = "https://care-point-hospital-management-syst.vercel.app/appointments";

        if (savedState == null || !savedState.equals(state)) {
            return redirect(redirectUrl + "?calendar=error");
        }

        try {
            googleOAuthService.exchangeAuthorizationCode(code);
            return redirect(redirectUrl + "?calendar=connected");

        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            return redirect(redirectUrl + "?calendar=error");
        }
    }

    private ResponseEntity<Void> redirect(String url) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }
}