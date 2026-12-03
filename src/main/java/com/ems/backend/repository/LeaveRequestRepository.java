package com.ems.backend.repository;

import com.ems.backend.model.LeaveRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends MongoRepository<LeaveRequest, String> {

    boolean existsByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String employeeId,
            LocalDate endDate,
            LocalDate startDate
    );

    boolean existsByEmployeeIdAndIdNotAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String employeeId,
            String id,
            LocalDate endDate,
            LocalDate startDate
    );

    List<LeaveRequest> findByEmployeeId(String employeeId);
}
