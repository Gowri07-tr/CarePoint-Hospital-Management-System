import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class PatientService {

    private apiUrl = 'https://carepoint-hospital-management-system-2u34.onrender.com/api/patients';

    constructor(private http: HttpClient) { }

    getPatients(): Observable<any[]> {
        return this.http.get<any[]>(this.apiUrl);
    }

    getPatientById(id: number): Observable<any> {
        return this.http.get<any>(`${this.apiUrl}/${id}`);
    }

    addPatient(patient: any): Observable<any> {
        return this.http.post<any>(this.apiUrl, patient);
    }

    updatePatient(id: number, patient: any): Observable<any> {
        return this.http.put<any>(`${this.apiUrl}/${id}`, patient);
    }

    deletePatient(id: number): Observable<any> {
        return this.http.delete<any>(`${this.apiUrl}/${id}`);
    }
}