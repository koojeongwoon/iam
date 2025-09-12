package com.tinyquest.iam.repository;

import com.tinyquest.iam.entity.Employee;
import com.tinyquest.iam.entity.Solution;
import com.tinyquest.iam.entity.Subscription;
import com.tinyquest.iam.entity.SubscriptionId;
import com.tinyquest.iam.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, SubscriptionId> {

    List<Subscription> findByEmployeeAndStatus(Employee employee, SubscriptionStatus status);

    /**
     * Finds subscriptions that are pending activation for a given solution.
     * These are users who are active (not abolished) but their subscription is still PENDING.
     * @param solution The solution to check for activation candidates.
     * @return A list of subscriptions to be activated.
     */
    @Query("SELECT s FROM Subscription s WHERE s.solution = :solution AND s.status = com.tinyquest.iam.enums.SubscriptionStatus.PENDING AND s.employee.abolishedAt IS NULL")
    List<Subscription> findActivationCandidates(@Param("solution") Solution solution);

    /**
     * Finds subscriptions that are pending deactivation for a given solution.
     * These are users who are inactive (abolished) but their subscription is still ACTIVE.
     * @param solution The solution to check for deactivation candidates.
     * @return A list of subscriptions to be deactivated.
     */
    @Query("SELECT s FROM Subscription s WHERE s.solution = :solution AND s.status = com.tinyquest.iam.enums.SubscriptionStatus.ACTIVE AND s.employee.abolishedAt IS NOT NULL")
    List<Subscription> findDeactivationCandidates(@Param("solution") Solution solution);
}
