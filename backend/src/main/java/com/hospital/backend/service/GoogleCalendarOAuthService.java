package com.hospital.backend.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Service
public class GoogleCalendarOAuthService {

    private static final String USER_ID = "admin";

    private static final List<String> SCOPES = List.of(
            "https://www.googleapis.com/auth/calendar.events");

    private final GoogleAuthorizationCodeFlow flow;

    @Value("${google.calendar.redirect-uri}")
    private String redirectUri;

    public GoogleCalendarOAuthService(
            @Value("${google.calendar.client-id}") String clientId,
            @Value("${google.calendar.client-secret}") String clientSecret,
            @Value("${google.calendar.token-directory}") String tokenDirectory) {

        System.out.println("========== GOOGLE CALENDAR CONFIG ==========");
        System.out.println("Client ID present: " +
                (clientId != null && !clientId.isBlank()));
        System.out.println("Client ID format valid: " +
                (clientId != null &&
                        clientId.endsWith(".apps.googleusercontent.com")));
        System.out.println("Client Secret present: " +
                (clientSecret != null && !clientSecret.isBlank()));
        System.out.println("Client ID length: " +
                (clientId == null ? 0 : clientId.length()));
        System.out.println("============================================");

        try {
            NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

            File directory = new File(tokenDirectory);
            if (!directory.exists() && !directory.mkdirs()) {
                throw new IOException("Could not create token directory");
            }

            this.flow = new GoogleAuthorizationCodeFlow.Builder(
                    httpTransport,
                    GsonFactory.getDefaultInstance(),
                    clientId,
                    clientSecret,
                    SCOPES)
                    .setDataStoreFactory(new FileDataStoreFactory(directory))
                    .setAccessType("offline")
                    .build();

        } catch (IOException | GeneralSecurityException e) {
            throw new RuntimeException(
                    "Failed to initialize Google Calendar OAuth", e);
        }
    }

    public String getAuthorizationUrl(String state) {
        return flow.newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .setState(state)
                .set("prompt", "consent")
                .build();
    }

    public void exchangeAuthorizationCode(String code) throws IOException {
        GoogleTokenResponse tokenResponse = flow.newTokenRequest(code)
                .setRedirectUri(redirectUri)
                .execute();

        flow.createAndStoreCredential(tokenResponse, USER_ID);
    }

    public boolean isConnected() throws IOException {
        return flow.loadCredential(USER_ID) != null;
    }

    public com.google.api.client.auth.oauth2.Credential getCredential()
            throws IOException {
        return flow.loadCredential(USER_ID);
    }
}
