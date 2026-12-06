import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { forkJoin } from 'rxjs';

import { DepartmentService } from '../../services/department.service';
import { DoctorService } from '../../services/doctor.service';
import { PatientService } from '../../services/patient.service';
import { AppointmentService } from '../../services/appointment.service';
import { AvailabilitySlotService } from '../../services/availability-slot.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  totalDepartments = 0;
  totalDoctors = 0;
  totalPatients = 0;
  totalAppointments = 0;
  todayAppointments = 0;
  activeAvailability = 0;

  loading = false;
  errorMessage = '';

  constructor(
    private departmentService: DepartmentService,
    private doctorService: DoctorService,
    private patientService: PatientService,
    private appointmentService: AppointmentService,
    private availabilityService: AvailabilitySlotService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    forkJoin({
      departments: this.departmentService.getDepartments(),
      doctors: this.doctorService.getDoctors(),
      patients: this.patientService.getPatients(),
      appointments: this.appointmentService.getAppointments(),
      availability: this.availabilityService.getAvailability()
    }).subscribe({
      next: (data) => {
        this.totalDepartments = data.departments.length;

        this.totalDoctors = data.doctors.filter(
          (doctor: any) => doctor.active
        ).length;

        this.totalPatients = data.patients.length;

        this.totalAppointments = data.appointments.length;

        const today = this.getLocalDate();

        this.todayAppointments = data.appointments.filter(
          (appointment: any) =>
            appointment.appointmentDate === today &&
            appointment.status !== 'CANCELLED'
        ).length;

        this.activeAvailability = data.availability.filter(
          (item: any) => item.active
        ).length;

        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load dashboard information.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  getLocalDate(): string {
    const date = new Date();

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }
}