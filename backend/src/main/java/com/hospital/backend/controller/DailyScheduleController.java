package com.hospital.backend.controller;

import com.hospital.backend.entity.Appointment;
import com.hospital.backend.repository.AppointmentRepository;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin(origins = "http://localhost:4200")
public class DailyScheduleController {

    private final AppointmentRepository appointmentRepository;

    public DailyScheduleController(
            AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    // GET daily schedule
    @GetMapping("/{date}")
    public ResponseEntity<List<Appointment>> getDailySchedule(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<Appointment> appointments = appointmentRepository
                .findByAppointmentDateOrderByStartTimeAsc(date);

        return ResponseEntity.ok(appointments);
    }
}