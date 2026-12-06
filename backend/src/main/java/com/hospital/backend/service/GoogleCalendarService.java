package com.hospital.backend.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;

import com.hospital.backend.entity.Appointment;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

@Service
public class GoogleCalendarService {

    private final GoogleCalendarOAuthService oauthService;

    private static final String TIME_ZONE = "Asia/Kolkata";

    public GoogleCalendarService(
            GoogleCalendarOAuthService oauthService) {
        this.oauthService = oauthService;
    }

    private com.google.api.services.calendar.Calendar getCalendar()
            throws IOException, GeneralSecurityException {

        var credential = oauthService.getCredential();

        if (credential == null) {
            return null;
        }

        return new com.google.api.services.calendar.Calendar.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                credential)
                .setApplicationName("Hospital Management System")
                .build();
    }

    private Event createEventDetails(Appointment appointment) {

        ZoneId zone = ZoneId.of(TIME_ZONE);

        ZonedDateTime start = ZonedDateTime.of(
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                zone);

        ZonedDateTime end = ZonedDateTime.of(
                appointment.getAppointmentDate(),
                appointment.getEndTime(),
                zone);

        Event event = new Event();

        event.setSummary(
                "Hospital Appointment - Dr. "
                        + appointment.getDoctor().getName());

        event.setDescription(
                "Patient: " + appointment.getPatient().getName()
                        + "\nDoctor: " + appointment.getDoctor().getName()
                        + "\nPurpose: " + appointment.getPurpose());

        event.setStart(new EventDateTime()
                .setDateTime(new DateTime(Date.from(start.toInstant())))
                .setTimeZone(TIME_ZONE));

        event.setEnd(new EventDateTime()
                .setDateTime(new DateTime(Date.from(end.toInstant())))
                .setTimeZone(TIME_ZONE));

        return event;
    }

    public String createEvent(Appointment appointment)
            throws IOException, GeneralSecurityException {

        var calendar = getCalendar();

        if (calendar == null) {
            return null;
        }

        Event event = createEventDetails(appointment);

        Event createdEvent = calendar.events()
                .insert("primary", event)
                .execute();

        return createdEvent.getId();
    }

    public void updateEvent(String eventId, Appointment appointment)
            throws IOException, GeneralSecurityException {

        if (eventId == null || eventId.isBlank()) {
            return;
        }

        var calendar = getCalendar();

        if (calendar == null) {
            return;
        }

        Event event = createEventDetails(appointment);

        calendar.events()
                .update("primary", eventId, event)
                .execute();
    }

    public void deleteEvent(String eventId)
            throws IOException, GeneralSecurityException {

        if (eventId == null || eventId.isBlank()) {
            return;
        }

        var calendar = getCalendar();

        if (calendar == null) {
            return;
        }

        calendar.events()
                .delete("primary", eventId)
                .execute();
    }
}