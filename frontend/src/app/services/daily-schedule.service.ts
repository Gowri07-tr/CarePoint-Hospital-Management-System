import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class DailyScheduleService {

    private apiUrl = 'https://carepoint-hospital-management-system-2u34.onrender.com/api/schedule';

    constructor(private http: HttpClient) { }

    getDailySchedule(date: string): Observable<any[]> {
        return this.http.get<any[]>(`${this.apiUrl}/${date}`);
    }
}