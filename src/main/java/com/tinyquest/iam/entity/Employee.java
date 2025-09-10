package com.tinyquest.iam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee") // Explicitly define table name
public class Employee extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long employeeSeq;

    @Column(unique = true, nullable = false)
    private String employeeEmail;

    // Getters and Setters
    public Long getEmployeeSeq() {
        return employeeSeq;
    }

    public void setEmployeeSeq(Long employeeSeq) {
        this.employeeSeq = employeeSeq;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }
}