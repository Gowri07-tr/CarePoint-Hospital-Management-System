import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { AppointmentService } from '../../services/appointment.service';
import { PatientService } from '../../services/patient.service';
import { DoctorService } from '../../services/doctor.service';

@Component({
  selector: 'app-appointments',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './appointments.html',
  styleUrl: './appointments.css'
})
export class Appointments implements OnInit {

  appointments: any[] = [];
  patients: any[] = [];
  doctors: any[] = [];

  statuses = ['BOOKED', 'COMPLETED', 'CANCELLED'];

  appointment: any = {
    patientId: null,
    doctorId: null,
    appointmentDate: '',
    startTime: '',
    endTime: '',
    status: 'BOOKED',
    purpose: ''
  };

  editingId: number | null = null;

  errorMessage = '';
  successMessage = '';
  loading = false;

  today = this.getLocalDate();

  constructor(
    private appointmentService: AppointmentService,
    private patientService: PatientService,
    private doctorService: DoctorService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadAppointments();
    this.loadPatients();
    this.loadDoctors();
  }

  getLocalDate(): string {
    const date = new Date();
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  loadAppointments(): void {
    this.loading = true;
    this.cdr.detectChanges();

    this.appointmentService.getAppointments().subscribe({
      next: (data) => {
        this.appointments = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load appointments.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadPatients(): void {
    this.patientService.getPatients().subscribe({
      next: (data) => {
        this.patients = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load patients.';
        this.cdr.detectChanges();
      }
    });
  }

  loadDoctors(): void {
    this.doctorService.getDoctors().subscribe({
      next: (data) => {
        this.doctors = data.filter((doctor: any) => doctor.active);
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load doctors.';
        this.cdr.detectChanges();
      }
    });
  }

  saveAppointment(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.appointment.patientId) {
      this.errorMessage = 'Please select a patient.';
      return;
    }

    if (!this.appointment.doctorId) {
      this.errorMessage = 'Please select a doctor.';
      return;
    }

    if (!this.appointment.appointmentDate) {
      this.errorMessage = 'Please select an appointment date.';
      return;
    }

    if (this.appointment.appointmentDate < this.today) {
      this.errorMessage = 'Appointment date cannot be in the past.';
      return;
    }

    if (!this.appointment.startTime || !this.appointment.endTime) {
      this.errorMessage = 'Please enter start time and end time.';
      return;
    }

    if (this.appointment.startTime >= this.appointment.endTime) {
      this.errorMessage = 'End time must be after start time.';
      return;
    }

    if (!this.appointment.status) {
      this.errorMessage = 'Please select appointment status.';
      return;
    }

    const appointmentData = {
      patient: {
        id: Number(this.appointment.patientId)
      },
      doctor: {
        id: Number(this.appointment.doctorId)
      },
      appointmentDate: this.appointment.appointmentDate,
      startTime: this.appointment.startTime,
      endTime: this.appointment.endTime,
      status: this.appointment.status,
      purpose: this.appointment.purpose
    };

    const isEditing = this.editingId !== null;

    const request = isEditing
      ? this.appointmentService.updateAppointment(
        this.editingId!,
        appointmentData
      )
      : this.appointmentService.addAppointment(appointmentData);

    request.subscribe({
      next: () => {
        this.successMessage = isEditing
          ? 'Appointment updated successfully.'
          : 'Appointment booked successfully.';

        this.resetForm();
        this.loadAppointments();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message ||
          'Unable to save appointment. Please check the details and availability.';
        this.cdr.detectChanges();
      }
    });
  }

  editAppointment(item: any): void {

    this.appointment = {
      patientId: item.patient?.id,
      doctorId: item.doctor?.id,
      appointmentDate: item.appointmentDate,
      startTime: item.startTime?.substring(0, 5),
      endTime: item.endTime?.substring(0, 5),
      status: item.status,
      purpose: item.purpose || ''
    };

    this.editingId = item.id;
    this.errorMessage = '';
    this.successMessage = '';
    this.cdr.detectChanges();

    document.querySelector('.appointment-form')?.scrollIntoView({
      behavior: 'smooth',
      block: 'start'
    });
  }

  cancelAppointment(item: any): void {
    if (!confirm('Are you sure you want to cancel this appointment?')) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.appointmentService.cancelAppointment(item.id).subscribe({
      next: () => {
        this.successMessage = 'Appointment cancelled successfully.';
        this.loadAppointments();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to cancel appointment.';
        this.cdr.detectChanges();
      }
    });
  }

  deleteAppointment(id: number): void {
    if (!confirm('Are you sure you want to delete this appointment?')) {
      return;
    }

    this.appointmentService.deleteAppointment(id).subscribe({
      next: () => {
        this.successMessage = 'Appointment deleted successfully.';
        this.loadAppointments();
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to delete appointment.';
        this.cdr.detectChanges();
      }
    });
  }

  resetForm(): void {
    this.appointment = {
      patientId: null,
      doctorId: null,
      appointmentDate: '',
      startTime: '',
      endTime: '',
      status: 'BOOKED',
      purpose: ''
    };

    this.editingId = null;
    this.errorMessage = '';
  }

  connectGoogleCalendar(): void {
    window.location.href = 'https://carepoint-hospital-management-system-2u34.onrender.com/api/calendar/connect';
  }
}