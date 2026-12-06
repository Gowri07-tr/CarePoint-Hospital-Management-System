import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  DepartmentService,
  Department
} from '../../services/department.service';

@Component({
  selector: 'app-departments',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './departments.html',
  styleUrl: './departments.css'
})
export class Departments implements OnInit {

  departments: Department[] = [];

  department: Department = {
    name: '',
    description: '',
    active: true
  };

  editingId: number | null = null;
  errorMessage = '';
  successMessage = '';
  loading = false;

  constructor(
    private departmentService: DepartmentService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadDepartments();
  }

  loadDepartments(): void {
    this.loading = true;
    this.cdr.detectChanges();

    this.departmentService.getDepartments().subscribe({
      next: (data) => {
        this.departments = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Unable to load departments.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  saveDepartment(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.department.name.trim()) {
      this.errorMessage = 'Department name is required.';
      return;
    }

    if (this.editingId !== null) {
      this.departmentService.updateDepartment(
        this.editingId,
        this.department
      ).subscribe({
        next: () => {
          this.successMessage = 'Department updated successfully.';
          this.resetForm();
          this.loadDepartments();
        },
        error: (error) => {
          this.errorMessage =
            error.error?.message || 'Unable to update department.';
          this.cdr.detectChanges();
        }
      });
    } else {
      this.departmentService.addDepartment(this.department).subscribe({
        next: () => {
          this.successMessage = 'Department added successfully.';
          this.resetForm();
          this.loadDepartments();
        },
        error: (error) => {
          this.errorMessage =
            error.error?.message || 'Unable to add department.';
          this.cdr.detectChanges();
        }
      });
    }
  }

  editDepartment(department: Department): void {
    this.department = {
      name: department.name,
      description: department.description,
      active: department.active
    };

    this.editingId = department.id!;
  }

  deleteDepartment(id: number): void {
    if (!confirm('Are you sure you want to delete this department?')) {
      return;
    }

    this.departmentService.deleteDepartment(id).subscribe({
      next: () => {
        this.successMessage = 'Department deleted successfully.';
        this.loadDepartments();
      },
      error: () => {
        this.errorMessage =
          'Unable to delete department. It may have associated doctors.';
        this.cdr.detectChanges();
      }
    });
  }

  resetForm(): void {
    this.department = {
      name: '',
      description: '',
      active: true
    };

    this.editingId = null;
    this.errorMessage = '';
  }
}