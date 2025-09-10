package com.tinyquest.iam.repository;

import com.tinyquest.iam.entity.Solution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolutionRepository extends JpaRepository<Solution, Long> {
    Solution findBySolutionName(String solutionName);
}
