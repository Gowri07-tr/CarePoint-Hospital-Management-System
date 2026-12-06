package com.hospital.backend.controller;

import com.hospital.backend.dto.BookingRequest;
import com.hospital.backend.entity.Appointment;
import com.hospital.backend.entity.AppointmentStatus;
import com.hospital.backend.service.AppointmentService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:4200")
public class AppointmentController {

        private final AppointmentService appointmentService;

        public AppointmentController(AppointmentService appointmentService) {
                this.appointmentService = appointmentService;
        }

        // PUBLIC PATIENT BOOKING
        @PostMapping("/public-booking")
        public ResponseEntity<Map<String, Object>> publicBooking(
                        @Valid @RequestBody BookingRequest request) {

                Appointment saved = appointmentService.bookPatientAppointment(request);

                Map<String, Object> response = Map.of(
                                "appointmentId", saved.getId(),
                                "appointmentDate", saved.getAppointmentDate(),
                                "startTime", saved.getStartTime(),
                                "endTime", saved.getEndTime(),
                                "status", saved.getStatus());

                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        // PUBLIC: GET BOOKED TIME RANGES
        @GetMapping("/public-slots")
        public ResponseEntity<List<Map<String, String>>> getPublicBookedSlots(
                        @RequestParam Long doctorId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

                return ResponseEntity.ok(
                                appointmentService.getPublicBookedTimeRanges(doctorId, date));
        }

        // CREATE appointment (existing)
        @PostMapping
        public ResponseEntity<Appointment> bookAppointment(
                        @Valid @RequestBody Appointment appointment) {

                return new ResponseEntity<>(
                                appointmentService.bookAppointment(appointment),
                                HttpStatus.CREATED);
        }

        // GET all appointments
        @GetMapping
        public ResponseEntity<List<Appointment>> getAllAppointments() {
                return ResponseEntity.ok(
                                appointmentService.getAllAppointments());
        }

        // GET appointment by ID
        @GetMapping("/{id}")
        public ResponseEntity<Appointment> getAppointmentById(
                        @PathVariable Long id) {

                return ResponseEntity.ok(
                                appointmentService.getAppointmentById(id));
        }

        // GET appointments by patient
        @GetMapping("/patient/{patientId}")
        public ResponseEntity<List<Appointment>> getAppointmentsByPatient(
                        @PathVariable Long patientId) {

                return ResponseEntity.ok(
                                appointmentService.getAppointmentsByPatient(patientId));
        }

        // GET appointments by doctor
        @GetMapping("/doctor/{doctorId}")
        public ResponseEntity<List<Appointment>> getAppointmentsByDoctor(
                        @PathVariable Long doctorId) {

                return ResponseEntity.ok(
                                appointmentService.getAppointmentsByDoctor(doctorId));
        }

        // GET appointments by date
        @GetMapping("/date/{date}")
        public ResponseEntity<List<Appointment>> getAppointmentsByDate(
                        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

                return ResponseEntity.ok(
                                appointmentService.getAppointmentsByDate(date));
        }

        // RESCHEDULE appointment
        @PutMapping("/{id}/reschedule")
        public ResponseEntity<Appointment> rescheduleAppointment(
                        @PathVariable Long id,
                        @Valid @RequestBody Appointment appointment) {

                return ResponseEntity.ok(
                                appointmentService.rescheduleAppointment(id, appointment));
        }

        // CANCEL appointment
        @PutMapping("/{id}/cancel")
        public ResponseEntity<Appointment> cancelAppointment(
                        @PathVariable Long id) {

                return ResponseEntity.ok(
                                appointmentService.cancelAppointment(id));
        }

        // UPDATE appointment status
        @PutMapping("/{id}/status")
        public ResponseEntity<Appointment> updateStatus(
                        @PathVariable Long id,
                        @RequestParam AppointmentStatus status) {

                return ResponseEntity.ok(
                                appointmentService.updateStatus(id, status));
        }

        // DELETE appointment
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteAppointment(
                        @PathVariable Long id) {

                appointmentService.deleteAppointment(id);

                return ResponseEntity.noContent().build();
        }
}