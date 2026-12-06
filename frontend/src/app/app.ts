import { Component } from '@angular/core';
import {
  RouterOutlet,
  RouterLink,
  RouterLinkActive,
  Router
} from '@angular/router';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  constructor(
    public router: Router,
    private authService: AuthService
  ) { }

  get isPatientPortal(): boolean {
    return this.router.url.startsWith('/book-appointment') ||
      this.router.url.startsWith('/patient');
  }

  get isAdminLogin(): boolean {
    return this.router.url.startsWith('/admin-login');
  }

  logout(): void {
    this.authService.logout().subscribe(() => {
      this.router.navigate(['/admin-login']);
    });
  }
}