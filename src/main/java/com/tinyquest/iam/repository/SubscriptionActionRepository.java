package com.tinyquest.iam.repository;

import com.tinyquest.iam.entity.SubscriptionAction;
import com.tinyquest.iam.enums.ActionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionActionRepository extends JpaRepository<SubscriptionAction, Long> {
    List<SubscriptionAction> findAllByStatus(ActionStatus status);
}
