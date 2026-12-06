package com.hospital.backend.service;

import com.hospital.backend.entity.Doctor;
import com.hospital.backend.entity.DoctorAvailability;

import com.hospital.backend.repository.DoctorAvailabilityRepository;
import com.hospital.backend.repository.DoctorRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorAvailabilityService {

    private final DoctorAvailabilityRepository availabilityRepository;
    private final DoctorRepository doctorRepository;

    public DoctorAvailabilityService(
            DoctorAvailabilityRepository availabilityRepository,
            DoctorRepository doctorRepository) {

        this.availabilityRepository = availabilityRepository;
        this.doctorRepository = doctorRepository;
    }

    // Check overlapping schedules
    private void checkOverlap(DoctorAvailability availability, Long excludeId) {

        List<DoctorAvailability> existingSchedules = availabilityRepository.findByDoctorIdAndDayOfWeek(
                availability.getDoctor().getId(),
                availability.getDayOfWeek());

        for (DoctorAvailability existing : existingSchedules) {

            if (excludeId != null && existing.getId().equals(excludeId)) {
                continue;
            }

            if (!existing.isActive()) {
                continue;
            }

            boolean overlaps = availability.getStartTime().isBefore(existing.getEndTime())
                    && availability.getEndTime().isAfter(existing.getStartTime());

            if (overlaps) {
                throw new RuntimeException(
                        "Doctor already has an overlapping schedule");
            }
        }
    }

    // CREATE availability
    public DoctorAvailability addAvailability(
            DoctorAvailability availability) {

        Doctor doctor = doctorRepository.findById(
                availability.getDoctor().getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (!doctor.isActive()) {
            throw new RuntimeException("Doctor is inactive");
        }

        availability.setDoctor(doctor);

        checkOverlap(availability, null);

        return availabilityRepository.save(availability);
    }

    // READ all availability
    public List<DoctorAvailability> getAllAvailability() {
        return availabilityRepository.findAll();
    }

    // READ availability by ID
    public DoctorAvailability getAvailabilityById(Long id) {
        return availabilityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Availability not found"));
    }

    // READ availability by doctor
    public List<DoctorAvailability> getAvailabilityByDoctor(Long doctorId) {

        return availabilityRepository.findByDoctorId(doctorId);
    }

    // UPDATE availability
    public DoctorAvailability updateAvailability(
            Long id, DoctorAvailability updatedAvailability) {

        DoctorAvailability existing = getAvailabilityById(id);

        Doctor doctor = doctorRepository.findById(
                updatedAvailability.getDoctor().getId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (!doctor.isActive()) {
            throw new RuntimeException("Doctor is inactive");
        }

        updatedAvailability.setDoctor(doctor);

        checkOverlap(updatedAvailability, id);

        existing.setDoctor(doctor);
        existing.setDayOfWeek(updatedAvailability.getDayOfWeek());
        existing.setStartTime(updatedAvailability.getStartTime());
        existing.setEndTime(updatedAvailability.getEndTime());
        existing.setSlotDurationMinutes(
                updatedAvailability.getSlotDurationMinutes());
        existing.setActive(updatedAvailability.isActive());

        return availabilityRepository.save(existing);
    }

    // DELETE availability
    public void deleteAvailability(Long id) {

        DoctorAvailability availability = getAvailabilityById(id);

        availabilityRepository.delete(availability);
    }
}