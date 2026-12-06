import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { DepartmentService } from '../../services/department.service';
import { DoctorService } from '../../services/doctor.service';

import { AppointmentService } from '../../services/appointment.service';
import { AvailabilitySlotService } from '../../services/availability-slot.service';

@Component({
  selector: 'app-book-appointment',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './book-appointment.html',
  styleUrl: './book-appointment.css'
})
export class BookAppointment implements OnInit {

  departments: any[] = [];
  doctors: any[] = [];
  availability: any[] = [];
  availableTimes: string[] = [];

  loading = false;
  submitting = false;
  successMessage = '';
  errorMessage = '';
  confirmationDetails: any = null;

  booking = {
    departmentId: '',
    doctorId: '',
    appointmentDate: '',
    startTime: '',
    endTime: '',
    name: '',
    email: '',
    phone: '',
    dateOfBirth: '',
    gender: '',
    address: '',
    purpose: ''
  };

  constructor(
    private departmentService: DepartmentService,
    private doctorService: DoctorService,

    private appointmentService: AppointmentService,
    private availabilityService: AvailabilitySlotService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadDepartments();
  }

  loadDepartments(): void {
    this.departmentService.getDepartments().subscribe({
      next: (data: any[]) => {
        this.departments = data.filter(d => d.active !== false);
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load departments.';
        this.cdr.detectChanges();
      }
    });
  }

  onDepartmentChange(): void {
    this.booking.doctorId = '';
    this.booking.startTime = '';
    this.doctors = [];
    this.availability = [];
    this.availableTimes = [];

    if (!this.booking.departmentId) return;

    this.doctorService.getDoctors().subscribe({
      next: (data: any[]) => {
        this.doctors = data.filter(
          d => d.active !== false &&
            String(d.department?.id) === String(this.booking.departmentId)
        );
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load doctors.';
        this.cdr.detectChanges();
      }
    });
  }

  onDoctorChange(): void {
    this.booking.startTime = '';
    this.availability = [];
    this.availableTimes = [];

    if (!this.booking.doctorId) return;

    this.availabilityService.getAvailabilityByDoctor(
      Number(this.booking.doctorId)
    ).subscribe({
      next: (data: any[]) => {
        this.availability = data.filter(a => a.active !== false);
        this.generateAvailableTimes();
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load doctor availability.';
        this.cdr.detectChanges();
      }
    });
  }

  onDateChange(): void {
    this.booking.startTime = '';
    this.generateAvailableTimes();
  }

  generateAvailableTimes(): void {
    this.availableTimes = [];

    if (
      !this.booking.appointmentDate ||
      !this.booking.doctorId ||
      !this.availability.length
    ) {
      return;
    }

    const selectedDate = new Date(
      this.booking.appointmentDate + 'T00:00:00'
    );

    const dayNames = [
      'SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY',
      'THURSDAY', 'FRIDAY', 'SATURDAY'
    ];

    const selectedDay = dayNames[selectedDate.getDay()];

    const matchingSchedule = this.availability.find(
      a => a.dayOfWeek === selectedDay
    );

    if (!matchingSchedule) {
      this.cdr.detectChanges();
      return;
    }

    const duration = matchingSchedule.slotDurationMinutes;

    let current = this.timeToMinutes(matchingSchedule.startTime);
    const end = this.timeToMinutes(matchingSchedule.endTime);

    const scheduledTimes: string[] = [];

    while (current + duration <= end) {
      scheduledTimes.push(this.minutesToTime(current));
      current += duration;
    }

    // Fetch only booked time ranges
    this.appointmentService.getPublicBookedSlots(
      Number(this.booking.doctorId),
      this.booking.appointmentDate
    ).subscribe({

      next: (bookedSlots: any[]) => {

        this.availableTimes = scheduledTimes.filter(time => {

          const slotStart = this.timeToMinutes(time);
          const slotEnd = slotStart + duration;

          return !bookedSlots.some(slot => {

            const bookedStart = this.timeToMinutes(
              slot.startTime
            );

            const bookedEnd = this.timeToMinutes(
              slot.endTime
            );

            return slotStart < bookedEnd &&
              slotEnd > bookedStart;
          });
        });

        this.cdr.detectChanges();
      },

      error: () => {
        this.availableTimes = [];
        this.errorMessage =
          'Unable to check booked slots. Please try again.';
        this.cdr.detectChanges();
      }
    });
  }

  timeToMinutes(time: string): number {
    const parts = time.substring(0, 5).split(':');
    return Number(parts[0]) * 60 + Number(parts[1]);
  }

  minutesToTime(minutes: number): string {
    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;

    return `${String(hours).padStart(2, '0')}:${String(mins).padStart(2, '0')}`;
  }

  bookAppointment(): void {

    this.successMessage = '';
    this.errorMessage = '';
    this.confirmationDetails = null;

    if (
      !this.booking.departmentId ||
      !this.booking.doctorId ||
      !this.booking.appointmentDate ||
      !this.booking.startTime ||
      !this.booking.name.trim() ||
      !this.booking.email.trim() ||
      !this.booking.phone.trim() ||
      !this.booking.dateOfBirth ||
      !this.booking.gender ||
      !this.booking.address.trim()
    ) {
      this.errorMessage = 'Please complete all required fields.';
      return;
    }

    if (!/^[0-9]{10}$/.test(this.booking.phone)) {
      this.errorMessage = 'Enter a valid 10-digit phone number.';
      return;
    }

    const selectedSchedule = this.availability.find(
      a => a.dayOfWeek === new Date(
        this.booking.appointmentDate + 'T00:00:00'
      ).toLocaleDateString('en-US', { weekday: 'long' }).toUpperCase()
    );

    if (!selectedSchedule) {
      this.errorMessage = 'The doctor is not available on this date.';
      return;
    }

    const duration = selectedSchedule.slotDurationMinutes;

    const startMinutes = this.timeToMinutes(this.booking.startTime);

    const endTime = this.minutesToTime(startMinutes + duration);

    const bookingData = {
      name: this.booking.name.trim(),
      email: this.booking.email.trim(),
      phone: this.booking.phone.trim(),
      dateOfBirth: this.booking.dateOfBirth,
      gender: this.booking.gender,
      address: this.booking.address.trim(),

      doctorId: Number(this.booking.doctorId),
      appointmentDate: this.booking.appointmentDate,
      startTime: this.booking.startTime + ':00',
      endTime: endTime + ':00',
      purpose: this.booking.purpose.trim()
    };

    this.submitting = true;

    this.appointmentService.bookPublicAppointment(bookingData).subscribe({

      next: () => {

        const selectedDoctor = this.doctors.find(
          d => String(d.id) === String(this.booking.doctorId)
        );

        const selectedDepartment = this.departments.find(
          d => String(d.id) === String(this.booking.departmentId)
        );

        this.confirmationDetails = {
          patientName: this.booking.name,
          doctorName: selectedDoctor?.name || '',
          departmentName: selectedDepartment?.name || '',
          date: this.booking.appointmentDate,
          time: this.booking.startTime,
          status: 'BOOKED'
        };

        this.successMessage =
          'Your appointment has been booked successfully!';

        this.booking.startTime = '';
        this.booking.purpose = '';

        this.submitting = false;
        this.cdr.detectChanges();
      },

      error: (error: any) => {

        this.errorMessage = error.error?.message ||
          'Unable to book this appointment. The selected slot may already be booked.';

        this.submitting = false;
        this.cdr.detectChanges();
      }
    });
  }
}