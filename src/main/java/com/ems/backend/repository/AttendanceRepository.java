package com.ems.backend.repository;

import com.ems.backend.model.Attendance;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends MongoRepository<Attendance, String> {

    boolean existsByEmployeeIdAndDate(String employeeId, LocalDate date);

    List<Attendance> findByEmployeeId(String employeeId);
}
