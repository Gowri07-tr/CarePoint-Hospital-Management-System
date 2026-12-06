package com.hospital.backend.controller;

import com.hospital.backend.entity.DoctorAvailability;
import com.hospital.backend.service.DoctorAvailabilityService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/availability")
@CrossOrigin(origins = "http://localhost:4200")
public class DoctorAvailabilityController {

    private final DoctorAvailabilityService availabilityService;

    public DoctorAvailabilityController(
            DoctorAvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    // CREATE availability
    @PostMapping
    public ResponseEntity<DoctorAvailability> addAvailability(
            @Valid @RequestBody DoctorAvailability availability) {

        return new ResponseEntity<>(
                availabilityService.addAvailability(availability),
                HttpStatus.CREATED);
    }

    // GET all availability
    @GetMapping
    public ResponseEntity<List<DoctorAvailability>> getAllAvailability() {

        return ResponseEntity.ok(
                availabilityService.getAllAvailability());
    }

    // GET availability by ID
    @GetMapping("/{id}")
    public ResponseEntity<DoctorAvailability> getAvailabilityById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                availabilityService.getAvailabilityById(id));
    }

    // GET availability by doctor ID
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<DoctorAvailability>> getAvailabilityByDoctor(
            @PathVariable Long doctorId) {

        return ResponseEntity.ok(
                availabilityService.getAvailabilityByDoctor(doctorId));
    }

    // UPDATE availability
    @PutMapping("/{id}")
    public ResponseEntity<DoctorAvailability> updateAvailability(
            @PathVariable Long id,
            @Valid @RequestBody DoctorAvailability availability) {

        return ResponseEntity.ok(
                availabilityService.updateAvailability(id, availability));
    }

    // DELETE availability
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAvailability(
            @PathVariable Long id) {

        availabilityService.deleteAvailability(id);

        return ResponseEntity.noContent().build();
    }
}