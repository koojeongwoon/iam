package com.tinyquest.iam.dto;

import com.tinyquest.iam.entity.Employee;

public class ProcessedEmployee {
    private Employee employee;
    private boolean isNew;

    public ProcessedEmployee(Employee employee, boolean isNew) {
        this.employee = employee;
        this.isNew = isNew;
    }

    public Employee getEmployee() {
        return employee;
    }

    public boolean isNew() {
        return isNew;
    }
}
