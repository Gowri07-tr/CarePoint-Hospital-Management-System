package com.hospital.backend.service;

import com.hospital.backend.entity.AppointmentStatus;
import com.hospital.backend.repository.AppointmentRepository;
import com.hospital.backend.repository.DoctorRepository;
import com.hospital.backend.repository.PatientRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public AnalyticsService(
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository) {

        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Get dashboard statistics
    public Map<String, Object> getDashboardStatistics() {

        Map<String, Object> statistics = new LinkedHashMap<>();

        LocalDate today = LocalDate.now();

        // Total active doctors
        statistics.put(
                "totalDoctors",
                doctorRepository.countByActiveTrue());

        // Total patients
        statistics.put(
                "totalPatients",
                patientRepository.count());

        // Total appointments
        statistics.put(
                "totalAppointments",
                appointmentRepository.count());

        // Today's appointments
        statistics.put(
                "todayAppointments",
                appointmentRepository.countByAppointmentDate(today));

        // Today's booked appointments
        statistics.put(
                "todayBooked",
                appointmentRepository.countByAppointmentDateAndStatus(
                        today, AppointmentStatus.BOOKED));

        // Completed appointments
        statistics.put(
                "completedAppointments",
                appointmentRepository.countByStatus(
                        AppointmentStatus.COMPLETED));

        // Cancelled appointments
        statistics.put(
                "cancelledAppointments",
                appointmentRepository.countByStatus(
                        AppointmentStatus.CANCELLED));

        // Department-wise appointment statistics
        statistics.put(
                "departmentStatistics",
                appointmentRepository.getDepartmentWiseAppointments(
                        AppointmentStatus.CANCELLED));

        return statistics;
    }
}