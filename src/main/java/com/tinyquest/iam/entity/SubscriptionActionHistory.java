package com.tinyquest.iam.entity;

import com.tinyquest.iam.enums.ActionStatus;
import com.tinyquest.iam.enums.ActionType;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "subscription_action_history")
@EntityListeners(AuditingEntityListener.class)
public class SubscriptionActionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long historySeq;

    // Duplicated fields from SubscriptionAction
    @Column(nullable = false)
    private Long actionSeq; // The ID of the SubscriptionAction being logged

    @Column(nullable = false)
    private Long jobExecutionId;

    @Column(nullable = false)
    private Long employeeSeq;

    @Column(nullable = false)
    private Long solutionSeq;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionType actionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionStatus status; // This status is the status of the action *at the time of logging*

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructors
    public SubscriptionActionHistory() {
    }

    public SubscriptionActionHistory(SubscriptionAction action) {
        this.actionSeq = action.getActionSeq();
        this.jobExecutionId = action.getJobExecutionId();
        this.employeeSeq = action.getEmployee().getEmployeeSeq();
        this.solutionSeq = action.getSolution().getSolutionSeq();
        this.actionType = action.getActionType();
        this.status = action.getStatus();
    }

    // Getters and Setters
    public Long getHistorySeq() {
        return historySeq;
    }

    public void setHistorySeq(Long historySeq) {
        this.historySeq = historySeq;
    }

    public Long getActionSeq() {
        return actionSeq;
    }

    public void setActionSeq(Long actionSeq) {
        this.actionSeq = actionSeq;
    }

    public Long getJobExecutionId() {
        return jobExecutionId;
    }

    public void setJobExecutionId(Long jobExecutionId) {
        this.jobExecutionId = jobExecutionId;
    }

    public Long getEmployeeSeq() {
        return employeeSeq;
    }

    public void setEmployeeSeq(Long employeeSeq) {
        this.employeeSeq = employeeSeq;
    }

    public Long getSolutionSeq() {
        return solutionSeq;
    }

    public void setSolutionSeq(Long solutionSeq) {
        this.solutionSeq = solutionSeq;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public void setActionType(ActionType actionType) {
        this.actionType = actionType;
    }

    public ActionStatus getStatus() {
        return status;
    }

    public void setStatus(ActionStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
