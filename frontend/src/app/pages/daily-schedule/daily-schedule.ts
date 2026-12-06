import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { DailyScheduleService } from '../../services/daily-schedule.service';

@Component({
  selector: 'app-daily-schedule',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './daily-schedule.html',
  styleUrl: './daily-schedule.css'
})
export class DailySchedule implements OnInit {

  appointments: any[] = [];
  selectedDate = this.getLocalDate();

  loading = false;
  errorMessage = '';

  constructor(
    private scheduleService: DailyScheduleService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadSchedule();
  }

  getLocalDate(): string {
    const date = new Date();
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  loadSchedule(): void {
    if (!this.selectedDate) {
      this.errorMessage = 'Please select a date.';
      this.cdr.detectChanges();
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.appointments = [];
    this.cdr.detectChanges();

    this.scheduleService.getDailySchedule(this.selectedDate).subscribe({
      next: (data) => {
        this.appointments = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load the daily schedule.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  onDateChange(): void {
    this.loadSchedule();
  }

  get totalAppointments(): number {
    return this.appointments.length;
  }

  get bookedAppointments(): number {
    return this.appointments.filter(
      appointment => appointment.status === 'BOOKED'
    ).length;
  }

  get completedAppointments(): number {
    return this.appointments.filter(
      appointment => appointment.status === 'COMPLETED'
    ).length;
  }

  get cancelledAppointments(): number {
    return this.appointments.filter(
      appointment => appointment.status === 'CANCELLED'
    ).length;
  }
}