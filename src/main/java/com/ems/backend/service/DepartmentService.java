package com.ems.backend.service;

import com.ems.backend.exception.ResourceNotFoundException;
import com.ems.backend.model.Department;
import com.ems.backend.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public Department findById(String id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
    }

    public Department create(Department department) {
        department.setId(null);
        return departmentRepository.save(department);
    }

    public Department update(String id, Department department) {
        findById(id);
        department.setId(id);
        return departmentRepository.save(department);
    }

    public void delete(String id) {
        Department department = findById(id);
        departmentRepository.delete(department);
    }
}
