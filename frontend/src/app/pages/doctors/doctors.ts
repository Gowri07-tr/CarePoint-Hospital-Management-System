import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { DoctorService } from '../../services/doctor.service';
import { DepartmentService, Department } from '../../services/department.service';

@Component({
  selector: 'app-doctors',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './doctors.html',
  styleUrl: './doctors.css'
})
export class Doctors implements OnInit {

  doctors: any[] = [];
  departments: Department[] = [];

  doctor: any = {
    name: '',
    specialization: '',
    phone: '',
    email: '',
    departmentId: null,
    active: true
  };

  editingId: number | null = null;

  errorMessage = '';
  successMessage = '';
  loading = false;

  constructor(
    private doctorService: DoctorService,
    private departmentService: DepartmentService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadDoctors();
    this.loadDepartments();
  }

  loadDoctors(): void {
    this.loading = true;
    this.cdr.detectChanges();

    this.doctorService.getDoctors().subscribe({
      next: (data) => {
        this.doctors = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load doctors.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadDepartments(): void {
    this.departmentService.getDepartments().subscribe({
      next: (data) => {
        this.departments = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load departments.';
        this.cdr.detectChanges();
      }
    });
  }

  saveDoctor(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.doctor.name.trim()) {
      this.errorMessage = 'Doctor name is required.';
      return;
    }

    if (!this.doctor.email.trim()) {
      this.errorMessage = 'Email is required.';
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.doctor.email)) {
      this.errorMessage = 'Enter a valid email address.';
      return;
    }

    if (!/^[0-9]{10}$/.test(this.doctor.phone)) {
      this.errorMessage = 'Phone number must contain exactly 10 digits.';
      return;
    }

    if (!this.doctor.specialization.trim()) {
      this.errorMessage = 'Specialization is required.';
      return;
    }

    if (!this.doctor.departmentId) {
      this.errorMessage = 'Please select a department.';
      return;
    }

    const doctorData = {
      name: this.doctor.name.trim(),
      email: this.doctor.email.trim(),
      phone: this.doctor.phone,
      specialization: this.doctor.specialization.trim(),
      active: this.doctor.active,
      department: {
        id: Number(this.doctor.departmentId)
      }
    };

    const isEditing = this.editingId !== null;

    const request = isEditing
      ? this.doctorService.updateDoctor(this.editingId!, doctorData)
      : this.doctorService.addDoctor(doctorData);

    request.subscribe({
      next: () => {
        this.successMessage = isEditing
          ? 'Doctor updated successfully.'
          : 'Doctor added successfully.';

        this.resetForm();
        this.loadDoctors();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to save doctor. Check the entered details.';
        this.cdr.detectChanges();
      }
    });
  }

  editDoctor(doctor: any): void {
    this.doctor = {
      name: doctor.name,
      specialization: doctor.specialization,
      phone: doctor.phone,
      email: doctor.email,
      departmentId: doctor.department?.id ?? doctor.departmentId ?? null,
      active: doctor.active
    };

    this.editingId = doctor.id;
  }

  deleteDoctor(id: number): void {
    if (!confirm('Are you sure you want to delete this doctor?')) {
      return;
    }

    this.doctorService.deleteDoctor(id).subscribe({
      next: () => {
        this.successMessage = 'Doctor deleted successfully.';
        this.loadDoctors();
      },
      error: () => {
        this.errorMessage = 'Unable to delete doctor.';
        this.cdr.detectChanges();
      }
    });
  }

  resetForm(): void {
    this.doctor = {
      name: '',
      specialization: '',
      phone: '',
      email: '',
      departmentId: null,
      active: true
    };

    this.editingId = null;
    this.errorMessage = '';
  }
}