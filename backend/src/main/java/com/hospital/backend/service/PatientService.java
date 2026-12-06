package com.hospital.backend.service;

import com.hospital.backend.entity.Patient;
import com.hospital.backend.repository.PatientRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // CREATE patient
    public Patient addPatient(Patient patient) {

        if (patientRepository.existsByEmailIgnoreCase(patient.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (patientRepository.existsByPhone(patient.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        return patientRepository.save(patient);
    }

    // READ all patients
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    // READ patient by ID
    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
    }

    // UPDATE patient
    public Patient updatePatient(Long id, Patient updatedPatient) {

        Patient patient = getPatientById(id);

        if (patientRepository.existsByEmailIgnoreCase(updatedPatient.getEmail())
                && !patient.getEmail().equalsIgnoreCase(updatedPatient.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (patientRepository.existsByPhone(updatedPatient.getPhone())
                && !patient.getPhone().equals(updatedPatient.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        patient.setName(updatedPatient.getName());
        patient.setEmail(updatedPatient.getEmail());
        patient.setPhone(updatedPatient.getPhone());
        patient.setDateOfBirth(updatedPatient.getDateOfBirth());
        patient.setGender(updatedPatient.getGender());
        patient.setAddress(updatedPatient.getAddress());

        return patientRepository.save(patient);
    }

    // DELETE patient
    public void deletePatient(Long id) {
        Patient patient = getPatientById(id);
        patientRepository.delete(patient);
    }
}