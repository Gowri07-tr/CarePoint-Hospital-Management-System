package com.hospital.backend.service;

import com.hospital.backend.entity.Appointment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class EmailNotificationService {

        @Value("${resend.api.key:}")
        private String apiKey;

        @Value("${resend.from:onboarding@resend.dev}")
        private String fromEmail;

        private final HttpClient httpClient;

        public EmailNotificationService() {
                this.httpClient = HttpClient.newBuilder()
                                .connectTimeout(Duration.ofSeconds(10))
                                .build();
        }

        private String escapeJson(String value) {
                if (value == null) {
                        return "";
                }

                StringBuilder result = new StringBuilder();

                for (char c : value.toCharArray()) {
                        switch (c) {
                                case '"' -> result.append("\\\"");
                                case '\\' -> result.append("\\\\");
                                case '\n' -> result.append("\\n");
                                case '\r' -> result.append("\\r");
                                case '\t' -> result.append("\\t");
                                default -> {
                                        if (c < 0x20) {
                                                result.append(String.format("\\u%04x", (int) c));
                                        } else {
                                                result.append(c);
                                        }
                                }
                        }
                }

                return result.toString();
        }

        private void sendEmail(String recipient, String subject, String body) {

                if (apiKey == null || apiKey.isBlank()) {
                        System.err.println("RESEND_API_KEY is not configured.");
                        return;
                }

                try {
                        System.out.println("Attempting to send email to: " + recipient);

                        String json = """
                                        {
                                          "from": "%s",
                                          "to": ["%s"],
                                          "subject": "%s",
                                          "text": "%s"
                                        }
                                        """.formatted(
                                        escapeJson(fromEmail),
                                        escapeJson(recipient),
                                        escapeJson(subject),
                                        escapeJson(body));

                        HttpRequest request = HttpRequest.newBuilder()
                                        .uri(URI.create("https://api.resend.com/emails"))
                                        .timeout(Duration.ofSeconds(15))
                                        .header("Authorization", "Bearer " + apiKey)
                                        .header("Content-Type", "application/json")
                                        .POST(HttpRequest.BodyPublishers.ofString(
                                                        json, StandardCharsets.UTF_8))
                                        .build();

                        HttpResponse<String> response = httpClient.send(
                                        request,
                                        HttpResponse.BodyHandlers.ofString());

                        System.out.println("Resend HTTP status: " + response.statusCode());
                        System.out.println("Resend response: " + response.body());

                        if (response.statusCode() >= 200 &&
                                        response.statusCode() < 300) {

                                System.out.println("EMAIL SENT SUCCESSFULLY");

                        } else {
                                System.err.println("EMAIL SENDING FAILED");
                        }

                } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();
                        System.err.println("Email sending interrupted: " + e.getMessage());

                } catch (IOException e) {

                        System.err.println("Email API connection failed: " + e.getMessage());

                } catch (Exception e) {

                        System.err.println("Unexpected email error: " + e.getMessage());
                }
        }

        // APPOINTMENT CONFIRMATION

        public void sendAppointmentConfirmationEmail(Appointment appointment) {

                String patientEmail = appointment.getPatient().getEmail();

                String body = "Dear " + appointment.getPatient().getName() + ",\n\n" +
                                "Your appointment at CarePoint has been successfully booked.\n\n" +
                                "Appointment Details:\n" +
                                "Doctor: " + appointment.getDoctor().getName() + "\n" +
                                "Date: " + appointment.getAppointmentDate() + "\n" +
                                "Time: " + appointment.getStartTime() + " - " +
                                appointment.getEndTime() + "\n\n" +
                                "Thank you for choosing CarePoint Hospital.\n\n" +
                                "CarePoint Hospital";

                sendEmail(
                                patientEmail,
                                "Your CarePoint Appointment Confirmation",
                                body);
        }

        // APPOINTMENT RESCHEDULING

        public void sendRescheduledEmail(
                        Appointment appointment,
                        LocalDate oldDate,
                        LocalTime oldStartTime,
                        LocalTime oldEndTime) {

                String patientEmail = appointment.getPatient().getEmail();

                String body = "Dear " + appointment.getPatient().getName() + ",\n\n" +
                                "Your appointment at CarePoint has been rescheduled.\n\n" +
                                "PREVIOUS APPOINTMENT:\n" +
                                "Date: " + oldDate + "\n" +
                                "Time: " + oldStartTime + " - " + oldEndTime + "\n\n" +
                                "UPDATED APPOINTMENT:\n" +
                                "Doctor: " + appointment.getDoctor().getName() + "\n" +
                                "Date: " + appointment.getAppointmentDate() + "\n" +
                                "Time: " + appointment.getStartTime() + " - " +
                                appointment.getEndTime() + "\n\n" +
                                "Thank you,\nCarePoint Hospital";

                sendEmail(
                                patientEmail,
                                "Your CarePoint Appointment Has Been Rescheduled",
                                body);
        }

        // APPOINTMENT CANCELLATION

        public void sendCancellationEmail(Appointment appointment) {

                String patientEmail = appointment.getPatient().getEmail();

                String body = "Dear " + appointment.getPatient().getName() + ",\n\n" +
                                "Your appointment at CarePoint has been cancelled.\n\n" +
                                "Appointment Details:\n" +
                                "Doctor: " + appointment.getDoctor().getName() + "\n" +
                                "Date: " + appointment.getAppointmentDate() + "\n" +
                                "Time: " + appointment.getStartTime() + " - " +
                                appointment.getEndTime() + "\n\n" +
                                "If you would like to book another appointment, please visit CarePoint.\n\n" +
                                "Thank you,\nCarePoint Hospital";

                sendEmail(
                                patientEmail,
                                "Your CarePoint Appointment Has Been Cancelled",
                                body);
        }
}