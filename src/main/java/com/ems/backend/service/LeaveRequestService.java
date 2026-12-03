package com.ems.backend.service;

import com.ems.backend.exception.BadRequestException;
import com.ems.backend.exception.ResourceNotFoundException;
import com.ems.backend.model.Employee;
import com.ems.backend.model.LeaveRequest;
import com.ems.backend.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeService employeeService;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository, EmployeeService employeeService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeService = employeeService;
    }

    public List<LeaveRequest> findAll() {
        return leaveRequestRepository.findAll();
    }

    public List<LeaveRequest> findByEmployeeId(String employeeId) {
        employeeService.findById(employeeId);
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }

    public LeaveRequest findById(String id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));
    }

    public LeaveRequest create(LeaveRequest leaveRequest) {
        leaveRequest.setId(null);
        Employee employee = employeeService.findById(leaveRequest.getEmployeeId());
        leaveRequest.setEmployeeId(employee.getId());
        validateDates(leaveRequest);
        if (hasOverlap(leaveRequest)) {
            throw new BadRequestException("Leave dates overlap an existing request");
        }
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.PENDING);
        return leaveRequestRepository.save(leaveRequest);
    }

    public LeaveRequest update(String id, LeaveRequest leaveRequest) {
        LeaveRequest existing = findById(id);
        Employee employee = employeeService.findById(leaveRequest.getEmployeeId());
        leaveRequest.setEmployeeId(employee.getId());
        validateDates(leaveRequest);
        if (hasOverlap(leaveRequest, id)) {
            throw new BadRequestException("Leave dates overlap an existing request");
        }
        leaveRequest.setId(id);
        leaveRequest.setStatus(existing.getStatus());
        return leaveRequestRepository.save(leaveRequest);
    }

    public LeaveRequest updateStatus(String id, LeaveRequest.LeaveStatus status) {
        if (status != LeaveRequest.LeaveStatus.APPROVED && status != LeaveRequest.LeaveStatus.REJECTED) {
            throw new BadRequestException("Leave status must be APPROVED or REJECTED");
        }
        LeaveRequest leaveRequest = findById(id);
        leaveRequest.setStatus(status);
        return leaveRequestRepository.save(leaveRequest);
    }

    public void delete(String id) {
        leaveRequestRepository.delete(findById(id));
    }

    private void validateDates(LeaveRequest leaveRequest) {
        if (leaveRequest.getEndDate().isBefore(leaveRequest.getStartDate())) {
            throw new BadRequestException("Leave end date must be on or after the start date");
        }
    }

    private boolean hasOverlap(LeaveRequest leaveRequest) {
        return leaveRequestRepository.existsByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                leaveRequest.getEmployeeId(),
                leaveRequest.getEndDate(),
                leaveRequest.getStartDate()
        );
    }

    private boolean hasOverlap(LeaveRequest leaveRequest, String excludedId) {
        return leaveRequestRepository
                .existsByEmployeeIdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        leaveRequest.getEmployeeId(),
                        excludedId,
                        leaveRequest.getEndDate(),
                        leaveRequest.getStartDate()
                );
    }
}
