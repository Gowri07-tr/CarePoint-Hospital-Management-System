import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-admin-login',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './admin-login.html',
    styleUrl: './admin-login.css'
})
export class AdminLogin {

    email = '';
    password = '';
    errorMessage = '';
    isLoading = false;

    constructor(
        private authService: AuthService,
        private router: Router
    ) { }

    login(): void {
        this.errorMessage = '';
        this.isLoading = true;

        this.authService.login(this.email, this.password).subscribe({
            next: (success) => {
                this.isLoading = false;

                if (success) {
                    this.router.navigate(['/dashboard']);
                } else {
                    this.errorMessage = 'Invalid email or password.';
                }
            },
            error: () => {
                this.isLoading = false;
                this.errorMessage = 'Unable to connect to the server.';
            }
        });
    }
}