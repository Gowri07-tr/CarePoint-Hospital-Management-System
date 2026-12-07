import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, catchError, of, tap } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class AuthService {

    private apiUrl = 'https://carepoint-hospital-management-system-2u34.onrender.com/api/auth';

    constructor(private http: HttpClient) { }

    login(email: string, password: string): Observable<boolean> {
        return this.http.post<any>(
            `${this.apiUrl}/login`,
            { email, password },
            { withCredentials: true }
        ).pipe(
            tap(() => localStorage.setItem('carepoint_admin', 'true')),
            map(() => true),
            catchError(() => of(false))
        );
    }

    isAdminLoggedIn(): Observable<boolean> {
        return this.http.get<any>(
            `${this.apiUrl}/check`,
            { withCredentials: true }
        ).pipe(
            map(response => response.authenticated === true),
            catchError(() => {
                localStorage.removeItem('carepoint_admin');
                return of(false);
            })
        );
    }

    logout(): Observable<boolean> {
        return this.http.post<any>(
            `${this.apiUrl}/logout`,
            {},
            { withCredentials: true }
        ).pipe(
            tap(() => localStorage.removeItem('carepoint_admin')),
            map(() => true),
            catchError(() => {
                localStorage.removeItem('carepoint_admin');
                return of(false);
            })
        );
    }
}