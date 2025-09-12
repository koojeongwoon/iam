package com.tinyquest.iam.batch.syncuser.processor;

import com.tinyquest.iam.dto.EmployeeData;
import com.tinyquest.iam.dto.ProcessedEmployee;
import com.tinyquest.iam.entity.Employee;
import com.tinyquest.iam.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class SyncUserItemProcessor implements ItemProcessor<EmployeeData, ProcessedEmployee> {

    private static final Logger log = LoggerFactory.getLogger(SyncUserItemProcessor.class);
    private final EmployeeRepository employeeRepository;

    // Tasklet에서 사용할 목록
    private List<String> syncedEmails;
    private List<String> newEmployeeEmails;

    public SyncUserItemProcessor(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        ExecutionContext jobContext = stepExecution.getJobExecution().getExecutionContext();
        
        // 전체 동기화 목록 초기화
        this.syncedEmails = new CopyOnWriteArrayList<>();
        jobContext.put("syncedEmails", this.syncedEmails);

        // 신규 입사자 목록 초기화
        this.newEmployeeEmails = new CopyOnWriteArrayList<>();
        jobContext.put("newEmployeeEmails", this.newEmployeeEmails);
    }

    @Override
    public ProcessedEmployee process(EmployeeData employeeData) throws Exception {
        // 1. 전체 동기화 목록에 추가
        syncedEmails.add(employeeData.email());

        Optional<Employee> existingEmployeeOpt = employeeRepository.findByEmployeeEmail(employeeData.email());

        return existingEmployeeOpt
                .map(existingEmployee -> new ProcessedEmployee(existingEmployee, false)) // 값이 있으면: 기존 직원 정보로 ProcessedEmployee 생성
                .orElseGet(() -> { // 값이 없으면: 신규 직원을 생성하고 ProcessedEmployee 생성
                    // 2. 신규 입사자 목록에 추가
                    newEmployeeEmails.add(employeeData.email());

                    // Employee 엔티티 생성 및 저장
                    Employee newEmployee = new Employee();
                    newEmployee.setEmployeeEmail(employeeData.email());
                    Employee savedEmployee = employeeRepository.save(newEmployee);
                    log.info("New employee {} saved.", savedEmployee.getEmployeeEmail());

                    return new ProcessedEmployee(savedEmployee, true);
                });
    }
}
