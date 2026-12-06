import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { PatientService } from '../../services/patient.service';

@Component({
  selector: 'app-patients',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './patients.html',
  styleUrl: './patients.css'
})
export class Patients implements OnInit {

  patients: any[] = [];

  patient: any = {
    name: '',
    email: '',
    phone: '',
    dateOfBirth: '',
    gender: '',
    address: ''
  };

  editingId: number | null = null;

  errorMessage = '';
  successMessage = '';
  loading = false;

  constructor(
    private patientService: PatientService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadPatients();
  }

  loadPatients(): void {
    this.loading = true;
    this.cdr.detectChanges();

    this.patientService.getPatients().subscribe({
      next: (data) => {
        this.patients = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Patient request failed:', error);
        this.loading = false;
        this.errorMessage = 'Unable to load patients.';
        this.cdr.detectChanges();
      }
    });
  }

  savePatient(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.patient.name.trim()) {
      this.errorMessage = 'Patient name is required.';
      return;
    }

    if (!this.patient.email.trim()) {
      this.errorMessage = 'Email is required.';
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.patient.email)) {
      this.errorMessage = 'Enter a valid email address.';
      return;
    }

    if (!/^[0-9]{10}$/.test(this.patient.phone)) {
      this.errorMessage = 'Phone number must contain exactly 10 digits.';
      return;
    }

    if (this.patient.dateOfBirth) {
      const selectedDate = new Date(this.patient.dateOfBirth);
      const today = new Date();
      today.setHours(0, 0, 0, 0);

      if (selectedDate >= today) {
        this.errorMessage = 'Date of birth must be in the past.';
        return;
      }
    }

    if (!this.patient.gender) {
      this.errorMessage = 'Please select gender.';
      return;
    }

    if (!this.patient.address.trim()) {
      this.errorMessage = 'Address is required.';
      return;
    }

    const patientData = {
      name: this.patient.name.trim(),
      email: this.patient.email.trim(),
      phone: this.patient.phone,
      dateOfBirth: this.patient.dateOfBirth || null,
      gender: this.patient.gender,
      address: this.patient.address.trim()
    };

    const isEditing = this.editingId !== null;

    const request = isEditing
      ? this.patientService.updatePatient(this.editingId!, patientData)
      : this.patientService.addPatient(patientData);

    request.subscribe({
      next: () => {
        this.successMessage = isEditing
          ? 'Patient updated successfully.'
          : 'Patient registered successfully.';

        this.resetForm();
        this.loadPatients();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to save patient. Check the entered details.';
        this.cdr.detectChanges();
      }
    });
  }

  editPatient(patient: any): void {
    this.patient = {
      name: patient.name,
      email: patient.email,
      phone: patient.phone,
      dateOfBirth: patient.dateOfBirth || '',
      gender: patient.gender,
      address: patient.address
    };

    this.editingId = patient.id;
    this.errorMessage = '';
    this.successMessage = '';
  }

  deletePatient(id: number): void {
    if (!confirm('Are you sure you want to delete this patient?')) {
      return;
    }

    this.patientService.deletePatient(id).subscribe({
      next: () => {
        this.successMessage = 'Patient deleted successfully.';
        this.loadPatients();
      },
      error: () => {
        this.errorMessage = 'Unable to delete patient.';
        this.cdr.detectChanges();
      }
    });
  }

  resetForm(): void {
    this.patient = {
      name: '',
      email: '',
      phone: '',
      dateOfBirth: '',
      gender: '',
      address: ''
    };

    this.editingId = null;
    this.errorMessage = '';
  }
}