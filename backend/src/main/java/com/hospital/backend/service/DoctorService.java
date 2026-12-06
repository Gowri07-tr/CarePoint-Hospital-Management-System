package com.hospital.backend.service;

import com.hospital.backend.entity.Doctor;
import com.hospital.backend.entity.Department;
import com.hospital.backend.repository.DoctorRepository;
import com.hospital.backend.repository.DepartmentRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public DoctorService(DoctorRepository doctorRepository,
            DepartmentRepository departmentRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    // CREATE doctor
    public Doctor addDoctor(Doctor doctor) {

        if (doctorRepository.existsByEmailIgnoreCase(doctor.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (doctorRepository.existsByPhone(doctor.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        Department department = departmentRepository.findById(
                doctor.getDepartment().getId()).orElseThrow(() -> new RuntimeException("Department not found"));

        if (!department.isActive()) {
            throw new RuntimeException("Cannot assign doctor to an inactive department");
        }

        doctor.setDepartment(department);

        return doctorRepository.save(doctor);
    }

    // READ all doctors
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    // READ doctor by ID
    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
    }

    // UPDATE doctor
    public Doctor updateDoctor(Long id, Doctor updatedDoctor) {

        Doctor doctor = getDoctorById(id);

        if (doctorRepository.existsByEmailIgnoreCase(updatedDoctor.getEmail())
                && !doctor.getEmail().equalsIgnoreCase(updatedDoctor.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (doctorRepository.existsByPhone(updatedDoctor.getPhone())
                && !doctor.getPhone().equals(updatedDoctor.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        Department department = departmentRepository.findById(
                updatedDoctor.getDepartment().getId()).orElseThrow(() -> new RuntimeException("Department not found"));

        if (!department.isActive()) {
            throw new RuntimeException("Cannot assign doctor to an inactive department");
        }

        doctor.setName(updatedDoctor.getName());
        doctor.setEmail(updatedDoctor.getEmail());
        doctor.setPhone(updatedDoctor.getPhone());
        doctor.setSpecialization(updatedDoctor.getSpecialization());
        doctor.setDepartment(department);
        doctor.setActive(updatedDoctor.isActive());

        return doctorRepository.save(doctor);
    }

    // DELETE doctor
    public void deleteDoctor(Long id) {
        Doctor doctor = getDoctorById(id);
        doctorRepository.delete(doctor);
    }
}