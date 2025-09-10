package com.tinyquest.iam.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Solution extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long solutionSeq;

    private String solutionName;

    // Getters and Setters
    public Long getSolutionSeq() {
        return solutionSeq;
    }

    public void setSolutionSeq(Long solutionSeq) {
        this.solutionSeq = solutionSeq;
    }

    public String getSolutionName() {
        return solutionName;
    }

    public void setSolutionName(String solutionName) {
        this.solutionName = solutionName;
    }
}