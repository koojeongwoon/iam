package com.tinyquest.iam.batch.syncuser.tasklet;

import com.tinyquest.iam.entity.SubscriptionAction;
import com.tinyquest.iam.enums.ActionStatus;
import com.tinyquest.iam.enums.ActionType;
import com.tinyquest.iam.enums.SubscriptionStatus;
import com.tinyquest.iam.repository.EmployeeRepository;
import com.tinyquest.iam.repository.SubscriptionActionRepository;
import com.tinyquest.iam.repository.SubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;

@Component
public class DetectTerminationTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(DetectTerminationTasklet.class);

    private final EmployeeRepository employeeRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionActionRepository actionRepository;

    public DetectTerminationTasklet(EmployeeRepository employeeRepository,
                                    SubscriptionRepository subscriptionRepository,
                                    SubscriptionActionRepository actionRepository) {
        this.employeeRepository = employeeRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.actionRepository = actionRepository;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Starting tasklet: DetectTerminationTasklet");

        var jobContext = chunkContext.getStepContext().getStepExecution().getJobExecution().getExecutionContext();
        var jobExecutionId = chunkContext.getStepContext().getStepExecution().getJobExecutionId();
        var syncedEmails = (List<String>) jobContext.get("syncedEmails");

        if (syncedEmails == null || syncedEmails.isEmpty()) {
            log.warn("Synced emails list is empty. Skipping termination detection.");
            jobContext.putInt("terminationCount", 0);
            return RepeatStatus.FINISHED;
        }

        var syncedEmailSet = new HashSet<>(syncedEmails);
        var localEmployees = employeeRepository.findAll();

        var actionsToSave = localEmployees.stream()
                .filter(employee -> !syncedEmailSet.contains(employee.getEmployeeEmail())) // 퇴사자 필터링
                .flatMap(terminatedEmployee ->
                        subscriptionRepository.findByEmployeeAndStatus(terminatedEmployee, SubscriptionStatus.ACTIVE).stream()
                                .map(activeSubscription -> {
                                    var action = new SubscriptionAction();
                                    action.setJobExecutionId(jobExecutionId);
                                    action.setEmployee(terminatedEmployee);
                                    action.setSolution(activeSubscription.getSolution());
                                    action.setActionType(ActionType.DEACTIVATE);
                                    action.setStatus(ActionStatus.PENDING);
                                    return action;
                                })
                )
                .toList();

        jobContext.putInt("terminationCount", actionsToSave.size());

        if (actionsToSave.isEmpty()) {
            log.info("No active subscriptions found for terminated employees. No DEACTIVATE actions to create.");
            return RepeatStatus.FINISHED;
        }

        var savedActions = actionRepository.saveAll(actionsToSave);
        log.info("Bulk inserted {} DEACTIVATE actions.", savedActions.size());

        var processedActions = (List<SubscriptionAction>) jobContext.get("processedActions");
        if (processedActions != null) {
            processedActions.addAll(savedActions);
            jobContext.put("processedActions", processedActions);
        } else {
            jobContext.put("processedActions", savedActions);
        }

        log.info("Finished tasklet: DetectTerminationTasklet");
        return RepeatStatus.FINISHED;
    }
}
