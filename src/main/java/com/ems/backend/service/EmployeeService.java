package com.ems.backend.service;

import com.ems.backend.exception.BadRequestException;
import com.ems.backend.exception.ResourceNotFoundException;
import com.ems.backend.model.Employee;
import com.ems.backend.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    public Employee findById(String id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    public Employee create(Employee employee) {
        employee.setId(null);
        employee.setEmail(normalizeEmail(employee.getEmail()));
        if (employeeRepository.existsByEmailIgnoreCase(employee.getEmail())) {
            throw new BadRequestException("An employee with this email already exists");
        }
        return employeeRepository.save(employee);
    }

    public Employee update(String id, Employee employee) {
        findById(id);
        employee.setEmail(normalizeEmail(employee.getEmail()));
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(employee.getEmail(), id)) {
            throw new BadRequestException("An employee with this email already exists");
        }
        employee.setId(id);
        return employeeRepository.save(employee);
    }

    public void delete(String id) {
        Employee employee = findById(id);
        employeeRepository.delete(employee);
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            throw new BadRequestException("Employee email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
