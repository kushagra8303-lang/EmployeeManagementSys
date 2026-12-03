package com.ems.backend.controller;

import com.ems.backend.model.Attendance;
import com.ems.backend.service.AttendanceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public List<Attendance> findAll() {
        return attendanceService.findAll();
    }

    @GetMapping("/{id}")
    public Attendance findById(@PathVariable String id) {
        return attendanceService.findById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<Attendance> findByEmployeeId(@PathVariable String employeeId) {
        return attendanceService.findByEmployeeId(employeeId);
    }

    @PostMapping
    public ResponseEntity<Attendance> checkIn(@Valid @RequestBody Attendance attendance) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.checkIn(attendance));
    }

    @PutMapping("/{id}/checkout")
    public Attendance checkOut(
            @PathVariable String id,
            @Valid @RequestBody CheckOutRequest request
    ) {
        return attendanceService.checkOut(id, request.checkOutTime());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        attendanceService.delete(id);
    }

    public record CheckOutRequest(@NotNull(message = "Check-out time is required") LocalTime checkOutTime) {
    }
}
