package com.hospital.backend.service;

import com.hospital.backend.dto.BookingRequest;
import com.hospital.backend.entity.*;
import com.hospital.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;

    private final GoogleCalendarService googleCalendarService;
    private final EmailNotificationService emailNotificationService;
    private final TransactionTemplate transactionTemplate;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            DoctorAvailabilityRepository availabilityRepository,
            GoogleCalendarService googleCalendarService,
            EmailNotificationService emailNotificationService,
            PlatformTransactionManager transactionManager) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
        this.googleCalendarService = googleCalendarService;
        this.emailNotificationService = emailNotificationService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    // VALIDATE APPOINTMENT DETAILS
    private void validateAppointment(
            Appointment appointment, Long excludeId) {

        Long doctorId = appointment.getDoctor().getId();
        Long patientId = appointment.getPatient().getId();

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        if (!doctor.isActive()) {
            throw new RuntimeException("Doctor is inactive");
        }

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        LocalDate date = appointment.getAppointmentDate();
        LocalTime start = appointment.getStartTime();
        LocalTime end = appointment.getEndTime();

        if (date == null || start == null || end == null || !end.isAfter(start)) {
            throw new RuntimeException("Invalid appointment date or time");
        }

        if (date.isBefore(LocalDate.now())) {
            throw new RuntimeException("Cannot book an appointment in the past");
        }

        if (date.isEqual(LocalDate.now())
                && !start.isAfter(LocalTime.now())) {

            throw new RuntimeException(
                    "Appointment time must be in the future");
        }

        // CHECK DOCTOR AVAILABILITY
        DayOfWeek day = date.getDayOfWeek();

        List<DoctorAvailability> schedules = availabilityRepository.findByDoctorIdAndDayOfWeek(
                doctorId, day);

        boolean withinAvailability = schedules.stream()
                .anyMatch(schedule -> schedule.isActive()
                        && !start.isBefore(schedule.getStartTime())
                        && !end.isAfter(schedule.getEndTime())
                        && java.time.Duration.between(start, end)
                                .toMinutes() == schedule.getSlotDurationMinutes());

        if (!withinAvailability) {
            throw new RuntimeException(
                    "Doctor is not available during the selected time");
        }

        // CHECK APPOINTMENT CONFLICTS
        List<Appointment> existingAppointments = appointmentRepository
                .findByDoctorIdAndAppointmentDateAndStatusNot(
                        doctorId, date,
                        AppointmentStatus.CANCELLED);

        for (Appointment existing : existingAppointments) {

            if (excludeId != null
                    && existing.getId().equals(excludeId)) {
                continue;
            }

            boolean overlaps = start.isBefore(existing.getEndTime())
                    && end.isAfter(existing.getStartTime());

            if (overlaps) {
                throw new RuntimeException(
                        "Doctor already has an appointment during this time");
            }
        }
    }

    // INITIALIZE DATA NEEDED BY EXTERNAL SERVICES
    private void initializeAppointmentData(Appointment appointment) {

        appointment.getPatient().getName();
        appointment.getPatient().getEmail();
        appointment.getDoctor().getName();
    }

    // CREATE APPOINTMENT
    public Appointment bookAppointment(Appointment appointment) {

        Appointment savedAppointment = transactionTemplate.execute(
                status -> {

                    validateAppointment(appointment, null);

                    appointment.setStatus(AppointmentStatus.BOOKED);

                    Appointment saved = appointmentRepository.save(appointment);

                    initializeAppointmentData(saved);

                    return saved;
                });

        if (savedAppointment == null) {
            throw new RuntimeException("Appointment creation failed");
        }

        // GOOGLE CALENDAR - AFTER DATABASE TRANSACTION
        try {

            String eventId = googleCalendarService.createEvent(savedAppointment);

            if (eventId != null) {

                savedAppointment.setCalendarEventId(eventId);

                transactionTemplate.execute(status -> appointmentRepository.save(savedAppointment));
            }

        } catch (Exception e) {

            System.err.println(
                    "Google Calendar event creation failed: "
                            + e.getMessage());
        }

        // SEND BOOKING CONFIRMATION EMAIL
        emailNotificationService.sendAppointmentConfirmationEmail(
                savedAppointment);

        return savedAppointment;
    }

    // PUBLIC PATIENT BOOKING
    public Appointment bookPatientAppointment(BookingRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getPhone().trim();

        Appointment appointment = transactionTemplate.execute(status -> {

            Patient patient = patientRepository
                    .findByEmailIgnoreCase(email)
                    .orElse(null);

            // REGISTER NEW PATIENT IF NOT FOUND
            if (patient == null) {

                if (patientRepository.existsByPhone(phone)) {
                    throw new RuntimeException(
                            "Phone number is already registered with another patient");
                }

                patient = new Patient();

                patient.setName(request.getName().trim());
                patient.setEmail(email);
                patient.setPhone(phone);
                patient.setDateOfBirth(request.getDateOfBirth());
                patient.setGender(request.getGender());
                patient.setAddress(request.getAddress().trim());

                patient = patientRepository.save(patient);
            }

            Doctor doctor = doctorRepository.findById(request.getDoctorId())
                    .orElseThrow(() -> new RuntimeException("Doctor not found"));

            Appointment newAppointment = new Appointment();

            newAppointment.setPatient(patient);
            newAppointment.setDoctor(doctor);

            newAppointment.setAppointmentDate(
                    request.getAppointmentDate());

            newAppointment.setStartTime(request.getStartTime());
            newAppointment.setEndTime(request.getEndTime());
            newAppointment.setPurpose(request.getPurpose());
            newAppointment.setStatus(AppointmentStatus.BOOKED);

            validateAppointment(newAppointment, null);

            Appointment saved = appointmentRepository.save(newAppointment);

            initializeAppointmentData(saved);

            return saved;
        });

        if (appointment == null) {
            throw new RuntimeException("Appointment creation failed");
        }

        // GOOGLE CALENDAR AFTER COMMIT
        try {

            String eventId = googleCalendarService.createEvent(appointment);

            if (eventId != null) {

                appointment.setCalendarEventId(eventId);

                transactionTemplate.execute(status -> appointmentRepository.save(appointment));
            }

        } catch (Exception e) {

            System.err.println(
                    "Google Calendar event creation failed: "
                            + e.getMessage());
        }

        // SEND BOOKING CONFIRMATION EMAIL
        emailNotificationService.sendAppointmentConfirmationEmail(
                appointment);

        return appointment;
    }

    // GET BOOKED TIME RANGES FOR PUBLIC BOOKING
    public List<Map<String, String>> getPublicBookedTimeRanges(
            Long doctorId, LocalDate date) {

        List<Object[]> results = appointmentRepository.findBookedTimeRanges(
                doctorId, date,
                AppointmentStatus.CANCELLED);

        List<Map<String, String>> bookedSlots = new ArrayList<>();

        for (Object[] row : results) {

            Map<String, String> slot = new HashMap<>();

            slot.put("startTime", row[0].toString());
            slot.put("endTime", row[1].toString());

            bookedSlots.add(slot);
        }

        return bookedSlots;
    }

    // READ ALL APPOINTMENTS
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // READ APPOINTMENT BY ID
    public Appointment getAppointmentById(Long id) {

        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
    }

    // READ APPOINTMENTS BY PATIENT
    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    // READ APPOINTMENTS BY DOCTOR
    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    // READ APPOINTMENTS BY DATE
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date);
    }

    // RESCHEDULE APPOINTMENT
    public Appointment rescheduleAppointment(
            Long id, Appointment updatedAppointment) {

        // DATABASE OPERATIONS INSIDE TRANSACTION
        Object[] result = transactionTemplate.execute(status -> {

            Appointment existing = appointmentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));

            if (existing.getStatus() == AppointmentStatus.CANCELLED
                    || existing.getStatus() == AppointmentStatus.COMPLETED) {

                throw new RuntimeException(
                        "Cancelled or completed appointments cannot be rescheduled");
            }

            LocalDate oldDate = existing.getAppointmentDate();
            LocalTime oldStart = existing.getStartTime();
            LocalTime oldEnd = existing.getEndTime();

            boolean changed = !oldDate.equals(updatedAppointment.getAppointmentDate())
                    || !oldStart.equals(updatedAppointment.getStartTime())
                    || !oldEnd.equals(updatedAppointment.getEndTime())
                    || !existing.getDoctor().getId()
                            .equals(updatedAppointment.getDoctor().getId());

            validateAppointment(updatedAppointment, id);

            existing.setDoctor(updatedAppointment.getDoctor());
            existing.setPatient(updatedAppointment.getPatient());
            existing.setAppointmentDate(
                    updatedAppointment.getAppointmentDate());
            existing.setStartTime(updatedAppointment.getStartTime());
            existing.setEndTime(updatedAppointment.getEndTime());
            existing.setPurpose(updatedAppointment.getPurpose());

            Appointment saved = appointmentRepository.save(existing);

            initializeAppointmentData(saved);

            return new Object[] {
                    saved, oldDate, oldStart, oldEnd, changed
            };
        });

        if (result == null) {
            throw new RuntimeException("Rescheduling failed");
        }

        Appointment saved = (Appointment) result[0];

        LocalDate oldDate = (LocalDate) result[1];
        LocalTime oldStart = (LocalTime) result[2];
        LocalTime oldEnd = (LocalTime) result[3];
        boolean changed = (Boolean) result[4];

        // GOOGLE CALENDAR AND EMAIL AFTER COMMIT
        if (changed) {

            try {

                if (saved.getCalendarEventId() != null) {

                    googleCalendarService.updateEvent(
                            saved.getCalendarEventId(), saved);

                } else {

                    String eventId = googleCalendarService.createEvent(saved);

                    if (eventId != null) {

                        saved.setCalendarEventId(eventId);

                        transactionTemplate.execute(status -> appointmentRepository.save(saved));
                    }
                }

            } catch (Exception e) {

                System.err.println(
                        "Google Calendar update failed: "
                                + e.getMessage());
            }

            try {

                emailNotificationService.sendRescheduledEmail(
                        saved, oldDate, oldStart, oldEnd);

            } catch (Exception e) {

                System.err.println(
                        "Rescheduling email failed: "
                                + e.getMessage());
            }
        }

        return saved;
    }

    // CANCEL APPOINTMENT
    public Appointment cancelAppointment(Long id) {

        Object[] cancellationResult = transactionTemplate.execute(status -> {

            Appointment appointment = appointmentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException(
                            "Appointment not found"));

            if (appointment.getStatus() == AppointmentStatus.COMPLETED) {

                throw new RuntimeException(
                        "Completed appointments cannot be cancelled");
            }

            if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
                initializeAppointmentData(appointment);
                return new Object[] { appointment, false };
            }

            appointment.setStatus(
                    AppointmentStatus.CANCELLED);

            Appointment saved = appointmentRepository.save(appointment);

            initializeAppointmentData(saved);

            return new Object[] { saved, true };
        });

        if (cancellationResult == null) {
            throw new RuntimeException("Cancellation failed");
        }

        Appointment cancelledAppointment = (Appointment) cancellationResult[0];
        boolean newlyCancelled = (Boolean) cancellationResult[1];

        if (newlyCancelled) {

            // EXTERNAL OPERATIONS AFTER COMMIT
            try {

                googleCalendarService.deleteEvent(
                        cancelledAppointment.getCalendarEventId());

            } catch (Exception e) {

                System.err.println(
                        "Google Calendar deletion failed: "
                                + e.getMessage());
            }

            try {

                emailNotificationService.sendCancellationEmail(
                        cancelledAppointment);

            } catch (Exception e) {

                System.err.println(
                        "Cancellation email failed: "
                                + e.getMessage());
            }
        }

        return cancelledAppointment;
    }

    // UPDATE APPOINTMENT STATUS
    public Appointment updateStatus(Long id, AppointmentStatus status) {

        if (status == AppointmentStatus.CANCELLED) {
            return cancelAppointment(id);
        }

        return transactionTemplate.execute(transactionStatus -> {

            Appointment appointment = getAppointmentById(id);

            appointment.setStatus(status);

            return appointmentRepository.save(appointment);
        });
    }

    // DELETE APPOINTMENT
    public void deleteAppointment(Long id) {

        Appointment appointment = transactionTemplate.execute(status -> {

            Appointment existing = appointmentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));

            initializeAppointmentData(existing);

            appointmentRepository.delete(existing);

            return existing;
        });

        // DELETE CALENDAR EVENT AFTER DATABASE COMMIT
        if (appointment != null) {

            try {

                googleCalendarService.deleteEvent(
                        appointment.getCalendarEventId());

            } catch (Exception e) {

                System.err.println(
                        "Google Calendar event deletion failed: "
                                + e.getMessage());
            }
        }
    }
}