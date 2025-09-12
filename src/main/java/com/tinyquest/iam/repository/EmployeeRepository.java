package com.tinyquest.iam.repository;

import com.tinyquest.iam.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeEmail(String employeeEmail);
}
