package com.hospital.backend.service;

import com.hospital.backend.dto.BookingRequest;
import com.hospital.backend.entity.*;
import com.hospital.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final GoogleCalendarService googleCalendarService;
    private final EmailNotificationService emailNotificationService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            DoctorAvailabilityRepository availabilityRepository,
            GoogleCalendarService googleCalendarService,
            EmailNotificationService emailNotificationService) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
        this.googleCalendarService = googleCalendarService;
        this.emailNotificationService = emailNotificationService;
    }

    // VALIDATE APPOINTMENT DETAILS
    private void validateAppointment(Appointment appointment, Long excludeId) {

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

        if (date.isEqual(LocalDate.now())
                && !start.isAfter(LocalTime.now())) {
            throw new RuntimeException("Appointment time must be in the future");
        }

        // CHECK DOCTOR AVAILABILITY
        DayOfWeek day = date.getDayOfWeek();

        List<DoctorAvailability> schedules = availabilityRepository.findByDoctorIdAndDayOfWeek(doctorId, day);

        boolean withinAvailability = schedules.stream().anyMatch(schedule -> schedule.isActive()
                && !start.isBefore(schedule.getStartTime())
                && !end.isAfter(schedule.getEndTime())
                && java.time.Duration.between(start, end).toMinutes() == schedule.getSlotDurationMinutes());

        if (!withinAvailability) {
            throw new RuntimeException(
                    "Doctor is not available during the selected time");
        }

        // CHECK APPOINTMENT CONFLICTS
        List<Appointment> existingAppointments = appointmentRepository
                .findByDoctorIdAndAppointmentDateAndStatusNot(
                        doctorId, date, AppointmentStatus.CANCELLED);

        for (Appointment existing : existingAppointments) {

            if (excludeId != null && existing.getId().equals(excludeId)) {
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

    // CREATE APPOINTMENT
    public Appointment bookAppointment(Appointment appointment) {

        validateAppointment(appointment, null);

        appointment.setStatus(AppointmentStatus.BOOKED);

        Appointment savedAppointment = appointmentRepository.save(appointment);

        // GOOGLE CALENDAR EVENT CREATION
        try {
            String eventId = googleCalendarService.createEvent(savedAppointment);

            if (eventId != null) {
                savedAppointment.setCalendarEventId(eventId);
                savedAppointment = appointmentRepository.save(savedAppointment);
            }

        } catch (Exception e) {
            System.err.println(
                    "Google Calendar event creation failed: "
                            + e.getMessage());
        }

        return savedAppointment;
    }

    // PUBLIC PATIENT BOOKING
    // Finds or registers patient and creates appointment in one operation
    public Appointment bookPatientAppointment(BookingRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getPhone().trim();

        // FIND EXISTING PATIENT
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

        // FIND DOCTOR
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // CREATE APPOINTMENT
        Appointment appointment = new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);

        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setStartTime(request.getStartTime());
        appointment.setEndTime(request.getEndTime());
        appointment.setPurpose(request.getPurpose());
        appointment.setStatus(AppointmentStatus.BOOKED);

        // USE EXISTING VALIDATION AND GOOGLE CALENDAR INTEGRATION
        return bookAppointment(appointment);
    }

    // GET BOOKED TIME RANGES FOR PUBLIC BOOKING
    public List<Map<String, String>> getPublicBookedTimeRanges(
            Long doctorId, LocalDate date) {

        List<Object[]> results = appointmentRepository.findBookedTimeRanges(
                doctorId,
                date,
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

        Appointment existing = getAppointmentById(id);

        if (existing.getStatus() == AppointmentStatus.CANCELLED
                || existing.getStatus() == AppointmentStatus.COMPLETED) {

            throw new RuntimeException(
                    "Cancelled or completed appointments cannot be rescheduled");
        }

        LocalDate oldDate = existing.getAppointmentDate();
        LocalTime oldStartTime = existing.getStartTime();
        LocalTime oldEndTime = existing.getEndTime();

        boolean appointmentChanged = !oldDate.equals(updatedAppointment.getAppointmentDate())
                || !oldStartTime.equals(updatedAppointment.getStartTime())
                || !oldEndTime.equals(updatedAppointment.getEndTime())
                || !existing.getDoctor().getId()
                        .equals(updatedAppointment.getDoctor().getId());

        validateAppointment(updatedAppointment, id);

        existing.setDoctor(updatedAppointment.getDoctor());
        existing.setPatient(updatedAppointment.getPatient());
        existing.setAppointmentDate(updatedAppointment.getAppointmentDate());
        existing.setStartTime(updatedAppointment.getStartTime());
        existing.setEndTime(updatedAppointment.getEndTime());
        existing.setPurpose(updatedAppointment.getPurpose());

        Appointment savedAppointment = appointmentRepository.save(existing);

        // UPDATE GOOGLE CALENDAR
        try {

            if (savedAppointment.getCalendarEventId() != null) {

                googleCalendarService.updateEvent(
                        savedAppointment.getCalendarEventId(),
                        savedAppointment);

            } else {

                String eventId = googleCalendarService.createEvent(savedAppointment);

                if (eventId != null) {
                    savedAppointment.setCalendarEventId(eventId);
                    savedAppointment = appointmentRepository.save(savedAppointment);
                }
            }

        } catch (Exception e) {
            System.err.println(
                    "Google Calendar update failed: " + e.getMessage());
        }

        // SEND RESCHEDULING EMAIL
        if (appointmentChanged) {

            try {
                emailNotificationService.sendRescheduledEmail(
                        savedAppointment,
                        oldDate,
                        oldStartTime,
                        oldEndTime);

            } catch (Exception e) {
                System.err.println(
                        "Rescheduling email failed: " + e.getMessage());
            }
        }

        return savedAppointment;
    }

    // CANCEL APPOINTMENT
    public Appointment cancelAppointment(Long id) {

        Appointment appointment = getAppointmentById(id);

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new RuntimeException(
                    "Completed appointments cannot be cancelled");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return appointment;
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        Appointment cancelledAppointment = appointmentRepository.save(appointment);

        // DELETE GOOGLE CALENDAR EVENT
        try {
            googleCalendarService.deleteEvent(
                    cancelledAppointment.getCalendarEventId());

        } catch (Exception e) {
            System.err.println(
                    "Google Calendar event deletion failed: "
                            + e.getMessage());
        }

        // SEND CANCELLATION EMAIL
        try {
            emailNotificationService.sendCancellationEmail(
                    cancelledAppointment);

        } catch (Exception e) {
            System.err.println(
                    "Cancellation email failed: " + e.getMessage());
        }

        return cancelledAppointment;
    }

    // UPDATE APPOINTMENT STATUS
    public Appointment updateStatus(Long id, AppointmentStatus status) {

        if (status == AppointmentStatus.CANCELLED) {
            return cancelAppointment(id);
        }

        Appointment appointment = getAppointmentById(id);

        appointment.setStatus(status);

        return appointmentRepository.save(appointment);
    }

    // DELETE APPOINTMENT
    public void deleteAppointment(Long id) {

        Appointment appointment = getAppointmentById(id);

        try {
            googleCalendarService.deleteEvent(
                    appointment.getCalendarEventId());

        } catch (Exception e) {
            System.err.println(
                    "Google Calendar event deletion failed: "
                            + e.getMessage());
        }

        appointmentRepository.delete(appointment);
    }
}