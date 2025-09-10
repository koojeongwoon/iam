package com.tinyquest.iam.repository;

import com.tinyquest.iam.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Employee findByEmployeeEmail(String employeeEmail);
}
