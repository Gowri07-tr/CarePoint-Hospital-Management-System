import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class AppointmentService {

    private apiUrl = 'https://carepoint-hospital-management-system-2u34.onrender.com/api/appointments';

    constructor(private http: HttpClient) { }

    // Get all appointments (Admin)
    getAppointments(): Observable<any[]> {
        return this.http.get<any[]>(this.apiUrl);
    }
    // Get booked time ranges for public booking
    getPublicBookedSlots(
        doctorId: number,
        date: string
    ): Observable<any[]> {

        return this.http.get<any[]>(
            `${this.apiUrl}/public-slots`,
            {
                params: {
                    doctorId: doctorId,
                    date: date
                }
            }
        );
    }

    // Get appointment by ID (Admin)
    getAppointmentById(id: number): Observable<any> {
        return this.http.get<any>(`${this.apiUrl}/${id}`);
    }

    // Public patient booking
    bookPublicAppointment(bookingData: any): Observable<any> {
        return this.http.post<any>(
            `${this.apiUrl}/public-booking`,
            bookingData
        );
    }

    // Existing admin booking
    addAppointment(appointment: any): Observable<any> {
        return this.http.post<any>(this.apiUrl, appointment);
    }

    // Reschedule appointment
    updateAppointment(id: number, appointment: any): Observable<any> {
        return this.http.put<any>(
            `${this.apiUrl}/${id}/reschedule`,
            appointment
        );
    }

    // Cancel appointment
    cancelAppointment(id: number): Observable<any> {
        return this.http.put<any>(
            `${this.apiUrl}/${id}/cancel`,
            {}
        );
    }

    // Update appointment status
    updateStatus(id: number, status: string): Observable<any> {
        return this.http.put<any>(
            `${this.apiUrl}/${id}/status?status=${status}`,
            {}
        );
    }

    // Delete appointment
    deleteAppointment(id: number): Observable<any> {
        return this.http.delete<any>(`${this.apiUrl}/${id}`);
    }
}