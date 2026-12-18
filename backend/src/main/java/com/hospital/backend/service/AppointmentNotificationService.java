package com.hospital.backend.service;

import com.hospital.backend.entity.Appointment;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class AppointmentNotificationService {

    private final GoogleCalendarService googleCalendarService;
    private final EmailNotificationService emailNotificationService;

    public AppointmentNotificationService(
            GoogleCalendarService googleCalendarService,
            EmailNotificationService emailNotificationService) {

        this.googleCalendarService = googleCalendarService;
        this.emailNotificationService = emailNotificationService;
    }

    public void createCalendarEvent(Appointment appointment) {
        try {
            String eventId = googleCalendarService.createEvent(appointment);

            if (eventId != null) {
                appointment.setCalendarEventId(eventId);
            }

        } catch (Exception e) {
            System.err.println("Calendar creation failed: " + e.getMessage());
        }
    }

    public void rescheduleNotifications(
            Appointment appointment,
            LocalDate oldDate,
            LocalTime oldStart,
            LocalTime oldEnd) {

        try {
            if (appointment.getCalendarEventId() != null) {
                googleCalendarService.updateEvent(
                        appointment.getCalendarEventId(), appointment);
            } else {
                createCalendarEvent(appointment);
            }
        } catch (Exception e) {
            System.err.println("Calendar update failed: " + e.getMessage());
        }

        try {
            emailNotificationService.sendRescheduledEmail(
                    appointment, oldDate, oldStart, oldEnd);
        } catch (Exception e) {
            System.err.println("Rescheduling email failed: " + e.getMessage());
        }
    }

    public void cancelNotifications(Appointment appointment) {
        try {
            googleCalendarService.deleteEvent(
                    appointment.getCalendarEventId());
        } catch (Exception e) {
            System.err.println("Calendar deletion failed: " + e.getMessage());
        }

        try {
            emailNotificationService.sendCancellationEmail(appointment);
        } catch (Exception e) {
            System.err.println("Cancellation email failed: " + e.getMessage());
        }
    }
}
