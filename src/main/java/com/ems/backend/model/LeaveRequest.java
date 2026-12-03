package com.ems.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "leave_requests")
public class LeaveRequest {

    @Id
    private String id;

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotNull(message = "Leave start date is required")
    private LocalDate startDate;

    @NotNull(message = "Leave end date is required")
    private LocalDate endDate;

    @NotBlank(message = "Leave reason is required")
    private String reason;

    private LeaveStatus status;

    public enum LeaveStatus {
        PENDING,
        APPROVED,
        REJECTED
    }
}
