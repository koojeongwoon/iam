package com.tinyquest.iam.entity;

import com.tinyquest.iam.enums.SubscriptionStatus;
import jakarta.persistence.*;

@Entity
@IdClass(SubscriptionId.class)
public class Subscription extends BaseEntity {

    @Id
    @ManyToOne
    @JoinColumn(name = "employee_seq")
    private Employee employee;

    @Id
    @ManyToOne
    @JoinColumn(name = "solution_seq")
    private Solution solution;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    // Getters and Setters
    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Solution getSolution() {
        return solution;
    }

    public void setSolution(Solution solution) {
        this.solution = solution;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }
}