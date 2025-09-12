package com.tinyquest.iam.batch.syncuser.tasklet;

import com.tinyquest.iam.entity.SubscriptionAction;
import com.tinyquest.iam.enums.ActionStatus;
import com.tinyquest.iam.enums.ActionType;
import com.tinyquest.iam.repository.EmployeeRepository;
import com.tinyquest.iam.repository.SolutionRepository;
import com.tinyquest.iam.repository.SubscriptionActionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class CreateActivationActionsTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(CreateActivationActionsTasklet.class);

    private final EmployeeRepository employeeRepository;
    private final SolutionRepository solutionRepository;
    private final SubscriptionActionRepository actionRepository;

    public CreateActivationActionsTasklet(EmployeeRepository employeeRepository,
                                          SolutionRepository solutionRepository,
                                          SubscriptionActionRepository actionRepository) {
        this.employeeRepository = employeeRepository;
        this.solutionRepository = solutionRepository;
        this.actionRepository = actionRepository;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Starting tasklet: CreateActivationActionsTasklet");

        var jobContext = chunkContext.getStepContext().getStepExecution().getJobExecution().getExecutionContext();
        var jobExecutionId = chunkContext.getStepContext().getStepExecution().getJobExecutionId();
        var newEmployeeEmails = (List<String>) jobContext.get("newEmployeeEmails");

        if (newEmployeeEmails == null || newEmployeeEmails.isEmpty()) {
            log.info("No new employees to process. Skipping activation action creation.");
            jobContext.put("processedActions", new CopyOnWriteArrayList<>());
            return RepeatStatus.FINISHED;
        }

        log.info("Found {} new employees. Preparing ACTIVATE actions.", newEmployeeEmails.size());

        var solutions = solutionRepository.findAll();
        if (solutions.isEmpty()) {
            log.warn("No solutions found. Cannot create activation actions.");
            return RepeatStatus.FINISHED;
        }

        var actionsToSave = newEmployeeEmails.stream()
                .flatMap(email -> employeeRepository.findByEmployeeEmail(email).stream()) // Optional을 Stream으로 변환
                .flatMap(employee -> solutions.stream()
                        .map(solution -> {
                            var action = new SubscriptionAction();
                            action.setJobExecutionId(jobExecutionId);
                            action.setEmployee(employee);
                            action.setSolution(solution);
                            action.setActionType(ActionType.ACTIVATE);
                            action.setStatus(ActionStatus.PENDING);
                            return action;
                        }))
                .toList();

        if (actionsToSave.isEmpty()) {
            log.info("No actions to create.");
            return RepeatStatus.FINISHED;
        }

        var savedActions = actionRepository.saveAll(actionsToSave);
        log.info("Bulk inserted {} ACTIVATE actions.", savedActions.size());

        jobContext.put("processedActions", new CopyOnWriteArrayList<>(savedActions));

        log.info("Finished tasklet: CreateActivationActionsTasklet");
        return RepeatStatus.FINISHED;
    }
}