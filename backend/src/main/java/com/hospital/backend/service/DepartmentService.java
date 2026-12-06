package com.hospital.backend.service;

import com.hospital.backend.entity.Department;
import com.hospital.backend.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // Add department
    public Department addDepartment(Department department) {

        if (departmentRepository.existsByNameIgnoreCase(department.getName())) {
            throw new RuntimeException("Department already exists");
        }

        return departmentRepository.save(department);
    }

    // Get all departments
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // Get department by ID
    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    // Update department
    public Department updateDepartment(Long id, Department updatedDepartment) {

        Department department = getDepartmentById(id);

        if (departmentRepository.existsByNameIgnoreCase(updatedDepartment.getName())
                && !department.getName().equalsIgnoreCase(updatedDepartment.getName())) {
            throw new RuntimeException("Department name already exists");
        }

        department.setName(updatedDepartment.getName());
        department.setDescription(updatedDepartment.getDescription());
        department.setActive(updatedDepartment.isActive());

        return departmentRepository.save(department);
    }

    // Delete department
    public void deleteDepartment(Long id) {
        Department department = getDepartmentById(id);
        departmentRepository.delete(department);
    }
}