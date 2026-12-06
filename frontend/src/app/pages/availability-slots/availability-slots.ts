import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { AvailabilitySlotService } from '../../services/availability-slot.service';
import { DoctorService } from '../../services/doctor.service';

@Component({
  selector: 'app-availability-slots',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './availability-slots.html',
  styleUrl: './availability-slots.css'
})
export class AvailabilitySlots implements OnInit {

  availabilities: any[] = [];
  doctors: any[] = [];

  days = [
    'MONDAY',
    'TUESDAY',
    'WEDNESDAY',
    'THURSDAY',
    'FRIDAY',
    'SATURDAY',
    'SUNDAY'
  ];

  availability: any = {
    doctorId: null,
    dayOfWeek: '',
    startTime: '',
    endTime: '',
    slotDurationMinutes: 30,
    active: true
  };

  editingId: number | null = null;

  errorMessage = '';
  successMessage = '';
  loading = false;

  constructor(
    private availabilityService: AvailabilitySlotService,
    private doctorService: DoctorService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadDoctors();
    this.loadAvailability();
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

  loadAvailability(): void {
    this.loading = true;
    this.cdr.detectChanges();

    this.availabilityService.getAvailability().subscribe({
      next: (data) => {
        this.availabilities = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load availability schedules.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  saveAvailability(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.availability.doctorId) {
      this.errorMessage = 'Please select a doctor.';
      return;
    }

    if (!this.availability.dayOfWeek) {
      this.errorMessage = 'Please select a working day.';
      return;
    }

    if (!this.availability.startTime || !this.availability.endTime) {
      this.errorMessage = 'Start time and end time are required.';
      return;
    }

    if (this.availability.startTime >= this.availability.endTime) {
      this.errorMessage = 'End time must be after start time.';
      return;
    }

    const duration = Number(this.availability.slotDurationMinutes);

    if (!Number.isInteger(duration) || duration < 10 || duration > 120) {
      this.errorMessage = 'Slot duration must be between 10 and 120 minutes.';
      return;
    }

    const availabilityData = {
      doctor: {
        id: Number(this.availability.doctorId)
      },
      dayOfWeek: this.availability.dayOfWeek,
      startTime: this.availability.startTime,
      endTime: this.availability.endTime,
      slotDurationMinutes: duration,
      active: this.availability.active
    };

    const isEditing = this.editingId !== null;

    const request = isEditing
      ? this.availabilityService.updateAvailability(
        this.editingId!,
        availabilityData
      )
      : this.availabilityService.addAvailability(availabilityData);

    request.subscribe({
      next: () => {
        this.successMessage = isEditing
          ? 'Availability updated successfully.'
          : 'Availability added successfully.';

        this.resetForm();
        this.loadAvailability();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message ||
          'Unable to save availability. Check the details or overlapping schedules.';
        this.cdr.detectChanges();
      }
    });
  }

  editAvailability(item: any): void {
    this.availability = {
      doctorId: item.doctor?.id,
      dayOfWeek: item.dayOfWeek,
      startTime: item.startTime?.substring(0, 5),
      endTime: item.endTime?.substring(0, 5),
      slotDurationMinutes: item.slotDurationMinutes,
      active: item.active
    };

    this.editingId = item.id;
    this.errorMessage = '';
    this.successMessage = '';
  }

  deleteAvailability(id: number): void {
    if (!confirm('Are you sure you want to delete this availability schedule?')) {
      return;
    }

    this.availabilityService.deleteAvailability(id).subscribe({
      next: () => {
        this.successMessage = 'Availability deleted successfully.';
        this.loadAvailability();
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to delete availability.';
        this.cdr.detectChanges();
      }
    });
  }

  resetForm(): void {
    this.availability = {
      doctorId: null,
      dayOfWeek: '',
      startTime: '',
      endTime: '',
      slotDurationMinutes: 30,
      active: true
    };

    this.editingId = null;
    this.errorMessage = '';
  }
}