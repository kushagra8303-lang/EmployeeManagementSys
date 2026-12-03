package com.ems.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "attendance")
public class Attendance {

    @Id
    private String id;

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotNull(message = "Attendance date is required")
    private LocalDate date;

    @NotNull(message = "Check-in time is required")
    private LocalTime checkInTime;

    private LocalTime checkOutTime;

    private AttendanceStatus status;

    public enum AttendanceStatus {
        PRESENT,
        LATE
    }
}
