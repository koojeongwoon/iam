package com.tinyquest.iam.repository;

import com.tinyquest.iam.entity.SubscriptionActionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionActionHistoryRepository extends JpaRepository<SubscriptionActionHistory, Long> {
}
