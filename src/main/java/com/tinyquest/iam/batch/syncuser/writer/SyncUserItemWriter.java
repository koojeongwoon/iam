package com.tinyquest.iam.batch.syncuser.writer;

import com.tinyquest.iam.dto.ProcessedEmployee;
import com.tinyquest.iam.entity.Employee;
import com.tinyquest.iam.entity.Solution;
import com.tinyquest.iam.entity.Subscription;
import com.tinyquest.iam.enums.SubscriptionStatus;
import com.tinyquest.iam.repository.EmployeeRepository;
import com.tinyquest.iam.repository.SolutionRepository;
import com.tinyquest.iam.repository.SubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SyncUserItemWriter implements ItemWriter<ProcessedEmployee> {

    private static final Logger log = LoggerFactory.getLogger(SyncUserItemWriter.class);
    private final EmployeeRepository employeeRepository;
    private final SolutionRepository solutionRepository;
    private final SubscriptionRepository subscriptionRepository;

    public SyncUserItemWriter(EmployeeRepository employeeRepository, SolutionRepository solutionRepository, SubscriptionRepository subscriptionRepository) {
        this.employeeRepository = employeeRepository;
        this.solutionRepository = solutionRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public void write(Chunk<? extends ProcessedEmployee> chunk) throws Exception {
        log.info("Writing chunk of {} processed employees.", chunk.getItems().size());
        List<Solution> solutions = solutionRepository.findAll();
        List<Subscription> subscriptionsToSave = new java.util.ArrayList<>();

        for (ProcessedEmployee processedEmployee : chunk.getItems()) {
            Employee employee = processedEmployee.getEmployee();
            if (processedEmployee.isNew()) {
                // Save new employee first to get generated ID
                employeeRepository.save(employee);
                log.info("Saved new employee: {}", employee.getEmployeeEmail());

                // Create subscriptions for new employee
                solutions.stream().map(solution -> {
                    Subscription subscription = new Subscription();
                    subscription.setEmployee(employee);
                    subscription.setSolution(solution);
                    subscription.setStatus(SubscriptionStatus.PENDING);
                    return subscription;
                }).forEach(subscriptionsToSave::add);
            } else {
                log.info("Employee {} already exists. No specific update logic implemented yet.", employee.getEmployeeEmail());
                // TODO: Add logic for updating existing employees if needed
            }
        }
        if (!subscriptionsToSave.isEmpty()) {
            subscriptionRepository.saveAll(subscriptionsToSave);
            log.info("Created {} new subscriptions.", subscriptionsToSave.size());
        }
    }
}
