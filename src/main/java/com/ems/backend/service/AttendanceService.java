package com.ems.backend.service;

import com.ems.backend.exception.BadRequestException;
import com.ems.backend.exception.ResourceNotFoundException;
import com.ems.backend.model.Attendance;
import com.ems.backend.model.Employee;
import com.ems.backend.repository.AttendanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceService {

    private static final LocalTime LATE_CUTOFF = LocalTime.of(9, 30);

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    public AttendanceService(AttendanceRepository attendanceRepository, EmployeeService employeeService) {
        this.attendanceRepository = attendanceRepository;
        this.employeeService = employeeService;
    }

    public List<Attendance> findAll() {
        return attendanceRepository.findAll();
    }

    public List<Attendance> findByEmployeeId(String employeeId) {
        employeeService.findById(employeeId);
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    public Attendance findById(String id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found: " + id));
    }

    public Attendance checkIn(Attendance attendance) {
        attendance.setId(null);
        if (attendanceRepository.existsByEmployeeIdAndDate(attendance.getEmployeeId(), attendance.getDate())) {
            throw new BadRequestException("Employee already has an attendance record for this date");
        }
        Employee employee = employeeService.findById(attendance.getEmployeeId());
        attendance.setEmployeeId(employee.getId());
        attendance.setStatus(attendance.getCheckInTime().isAfter(LATE_CUTOFF)
                ? Attendance.AttendanceStatus.LATE
                : Attendance.AttendanceStatus.PRESENT);
        attendance.setCheckOutTime(null);
        return attendanceRepository.save(attendance);
    }

    public Attendance checkOut(String id, LocalTime checkOutTime) {
        Attendance attendance = findById(id);
        if (checkOutTime.isBefore(attendance.getCheckInTime())) {
            throw new BadRequestException("Check-out time cannot be before check-in time");
        }
        attendance.setCheckOutTime(checkOutTime);
        return attendanceRepository.save(attendance);
    }

    public void delete(String id) {
        attendanceRepository.delete(findById(id));
    }

}
