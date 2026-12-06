package com.hospital.backend.repository;

import com.hospital.backend.entity.Appointment;
import com.hospital.backend.entity.AppointmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository
                extends JpaRepository<Appointment, Long> {

        List<Appointment> findByPatientId(Long patientId);

        List<Appointment> findByDoctorId(Long doctorId);

        List<Appointment> findByAppointmentDate(LocalDate date);

        List<Appointment> findByDoctorIdAndAppointmentDate(
                        Long doctorId, LocalDate date);

        List<Appointment> findByAppointmentDateOrderByStartTimeAsc(
                        LocalDate date);

        List<Appointment> findByDoctorIdAndAppointmentDateAndStatusNot(
                        Long doctorId,
                        LocalDate date,
                        AppointmentStatus status);

        // Retrieve only booked time ranges for public slot checking
        @Query("""
                        SELECT a.startTime, a.endTime
                        FROM Appointment a
                        WHERE a.doctor.id = :doctorId
                        AND a.appointmentDate = :date
                        AND a.status <> :status
                        """)
        List<Object[]> findBookedTimeRanges(
                        @Param("doctorId") Long doctorId,
                        @Param("date") LocalDate date,
                        @Param("status") AppointmentStatus status);

        long countByStatus(AppointmentStatus status);

        long countByAppointmentDate(LocalDate date);

        long countByAppointmentDateAndStatus(
                        LocalDate date, AppointmentStatus status);

        @Query("""
                        SELECT d.department.name, COUNT(a)
                        FROM Appointment a
                        JOIN a.doctor d
                        WHERE a.status <> :status
                        GROUP BY d.department.name
                        """)
        List<Object[]> getDepartmentWiseAppointments(
                        @Param("status") AppointmentStatus status);
}