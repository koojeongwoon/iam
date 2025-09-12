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
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class SyncUserItemWriter implements ItemWriter<ProcessedEmployee>, StepExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(SyncUserItemWriter.class);
    private final EmployeeRepository employeeRepository;
    private final SolutionRepository solutionRepository;
    private final SubscriptionRepository subscriptionRepository;
    private StepExecution stepExecution;
    private final AtomicInteger newEmployeeCount = new AtomicInteger(0);


    public SyncUserItemWriter(EmployeeRepository employeeRepository, SolutionRepository solutionRepository, SubscriptionRepository subscriptionRepository) {
        this.employeeRepository = employeeRepository;
        this.solutionRepository = solutionRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
        this.stepExecution.getJobExecution().getExecutionContext().putInt("newEmployeeCount", 0);
        newEmployeeCount.set(0);
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        stepExecution.getJobExecution().getExecutionContext().putInt("newEmployeeCount", newEmployeeCount.get());
        return stepExecution.getExitStatus();
    }

    @Override
    public void write(Chunk<? extends ProcessedEmployee> chunk) throws Exception {
        log.info("Writing chunk of {} processed employees.", chunk.getItems().size());
        List<Solution> solutions = solutionRepository.findAll();
        List<Subscription> subscriptionsToSave = new ArrayList<>();

        for (ProcessedEmployee processedEmployee : chunk.getItems()) {
            Employee employee = processedEmployee.getEmployee();
            if (processedEmployee.isNew()) {
                newEmployeeCount.incrementAndGet();
                // Save new employee first to get generated ID
                employeeRepository.save(employee);
                log.info("Saved new employee: {}", employee.getEmployeeEmail());

                subscriptionsToSave.addAll(
                        solutions.stream()
                                .map(solution -> {
                                    Subscription s = new Subscription();
                                    s.setEmployee(employee);
                                    s.setSolution(solution);
                                    s.setStatus(SubscriptionStatus.PENDING);
                                    return s;
                                })
                                .toList() // Java 16+ (읽기 전용 리스트) - addAll에는 문제 없음
                );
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
