import { Routes } from '@angular/router';

import { Dashboard } from './pages/dashboard/dashboard';
import { Departments } from './pages/departments/departments';
import { Doctors } from './pages/doctors/doctors';
import { Patients } from './pages/patients/patients';
import { Appointments } from './pages/appointments/appointments';
import { DailySchedule } from './pages/daily-schedule/daily-schedule';
import { AvailabilitySlots } from './pages/availability-slots/availability-slots';
import { BookAppointment } from './pages/book-appointment/book-appointment';

import { AdminLogin } from './pages/admin-login/admin-login';
import { adminGuard } from './guards/admin.guard';

export const routes: Routes = [

  // Patient portal
  { path: '', redirectTo: 'book-appointment', pathMatch: 'full' },
  { path: 'book-appointment', component: BookAppointment },

  // Administrator login
  { path: 'admin-login', component: AdminLogin },

  // Protected administrator pages
  { path: 'dashboard', component: Dashboard, canActivate: [adminGuard] },
  { path: 'departments', component: Departments, canActivate: [adminGuard] },
  { path: 'doctors', component: Doctors, canActivate: [adminGuard] },
  { path: 'patients', component: Patients, canActivate: [adminGuard] },
  { path: 'appointments', component: Appointments, canActivate: [adminGuard] },
  { path: 'availability', component: AvailabilitySlots, canActivate: [adminGuard] },
  { path: 'daily-schedule', component: DailySchedule, canActivate: [adminGuard] },

  { path: '**', redirectTo: 'book-appointment' }

];