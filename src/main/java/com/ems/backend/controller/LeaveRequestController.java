package com.ems.backend.controller;

import com.ems.backend.exception.BadRequestException;
import com.ems.backend.model.LeaveRequest;
import com.ems.backend.service.LeaveRequestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/v1/leaves")
@CrossOrigin(origins = "*")
@Validated
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    public LeaveRequestController(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    @GetMapping
    public List<LeaveRequest> findAll() {
        return leaveRequestService.findAll();
    }

    @GetMapping("/{id}")
    public LeaveRequest findById(@PathVariable String id) {
        return leaveRequestService.findById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<LeaveRequest> findByEmployeeId(@PathVariable String employeeId) {
        return leaveRequestService.findByEmployeeId(employeeId);
    }

    @PostMapping
    public ResponseEntity<LeaveRequest> create(@Valid @RequestBody LeaveRequest leaveRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leaveRequestService.create(leaveRequest));
    }

    @PutMapping("/{id}")
    public LeaveRequest update(@PathVariable String id, @Valid @RequestBody LeaveRequest leaveRequest) {
        return leaveRequestService.update(id, leaveRequest);
    }

    @PutMapping("/{id}/status")
    public LeaveRequest updateStatus(@PathVariable String id, @Valid @RequestBody StatusUpdateRequest request) {
        LeaveRequest.LeaveStatus status;
        try {
            status = LeaveRequest.LeaveStatus.valueOf(request.status().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Leave status must be APPROVED or REJECTED");
        }
        return leaveRequestService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        leaveRequestService.delete(id);
    }

    public record StatusUpdateRequest(@NotBlank(message = "Leave status is required") String status) {
    }
}
