package com.tinyquest.iam.batch.syncuser.processor;

import com.tinyquest.iam.dto.EmployeeData;
import com.tinyquest.iam.dto.ProcessedEmployee;
import com.tinyquest.iam.entity.Employee;
import com.tinyquest.iam.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class SyncUserItemProcessor implements ItemProcessor<EmployeeData, ProcessedEmployee> {

    private static final Logger log = LoggerFactory.getLogger(SyncUserItemProcessor.class);
    private final EmployeeRepository employeeRepository;

    public SyncUserItemProcessor(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public ProcessedEmployee process(EmployeeData employeeData) throws Exception {
        Employee existingEmployee = employeeRepository.findByEmployeeEmail(employeeData.email());
        if (existingEmployee != null) {
            log.info("Employee {} already exists. Preparing for update.", employeeData.email());
            return new ProcessedEmployee(existingEmployee, false);
        } else {
            log.info("Processing new employee: {}", employeeData.email());
            Employee newEmployee = new Employee();
            newEmployee.setEmployeeEmail(employeeData.email());
            return new ProcessedEmployee(newEmployee, true);
        }
    }
}
