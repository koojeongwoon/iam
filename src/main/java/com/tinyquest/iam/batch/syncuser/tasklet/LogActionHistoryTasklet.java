package com.tinyquest.iam.batch.syncuser.tasklet;

import com.tinyquest.iam.entity.SubscriptionAction;
import com.tinyquest.iam.entity.SubscriptionActionHistory;
import com.tinyquest.iam.repository.SubscriptionActionHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LogActionHistoryTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(LogActionHistoryTasklet.class);

    private final SubscriptionActionHistoryRepository historyRepository;

    public LogActionHistoryTasklet(SubscriptionActionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Starting tasklet: LogActionHistoryTasklet");

        var jobContext = chunkContext.getStepContext().getStepExecution().getJobExecution().getExecutionContext();
        var processedActions = (List<SubscriptionAction>) jobContext.get("processedActions");

        if (processedActions == null || processedActions.isEmpty()) {
            log.info("No processed actions found to log. Skipping history creation.");
            return RepeatStatus.FINISHED;
        }

        var historiesToSave = processedActions.stream()
                .map(SubscriptionActionHistory::new) // 생성자 참조 사용 (이제 액션의 모든 필드를 복사)
                .toList(); // .collect(Collectors.toList()) 대신 .toList() 사용

        historyRepository.saveAll(historiesToSave);
        log.info("Bulk inserted {} action history records.", historiesToSave.size());

        log.info("Finished tasklet: LogActionHistoryTasklet");
        return RepeatStatus.FINISHED;
    }
}