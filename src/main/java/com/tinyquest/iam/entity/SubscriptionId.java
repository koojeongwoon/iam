package com.tinyquest.iam.entity;

import java.io.Serializable;
import java.util.Objects;

public class SubscriptionId implements Serializable {

    private Long employee;
    private Long solution;

    // Constructors, equals, and hashCode

    public SubscriptionId() {
    }

    public SubscriptionId(Long employee, Long solution) {
        this.employee = employee;
        this.solution = solution;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SubscriptionId that = (SubscriptionId) o;
        return Objects.equals(employee, that.employee) &&
               Objects.equals(solution, that.solution);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employee, solution);
    }
}
