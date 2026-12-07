import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class AvailabilitySlotService {

    private apiUrl = 'https://carepoint-hospital-management-system-2u34.onrender.com/api/availability';

    constructor(private http: HttpClient) { }

    getAvailability(): Observable<any[]> {
        return this.http.get<any[]>(this.apiUrl);
    }

    getAvailabilityById(id: number): Observable<any> {
        return this.http.get<any>(`${this.apiUrl}/${id}`);
    }

    getAvailabilityByDoctor(doctorId: number): Observable<any[]> {
        return this.http.get<any[]>(`${this.apiUrl}/doctor/${doctorId}`);
    }

    addAvailability(availability: any): Observable<any> {
        return this.http.post<any>(this.apiUrl, availability);
    }

    updateAvailability(id: number, availability: any): Observable<any> {
        return this.http.put<any>(`${this.apiUrl}/${id}`, availability);
    }

    deleteAvailability(id: number): Observable<any> {
        return this.http.delete<any>(`${this.apiUrl}/${id}`);
    }
}