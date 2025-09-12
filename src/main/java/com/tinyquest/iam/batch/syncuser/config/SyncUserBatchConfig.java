package com.tinyquest.iam.batch.syncuser.config;

import com.tinyquest.iam.batch.syncuser.decider.ActivationDecider;
import com.tinyquest.iam.batch.syncuser.decider.LogHistoryDecider;
import com.tinyquest.iam.batch.syncuser.decider.TerminationDecider;
import com.tinyquest.iam.batch.syncuser.processor.SyncUserItemProcessor;
import com.tinyquest.iam.batch.syncuser.reader.SyncUserItemReader;
import com.tinyquest.iam.batch.syncuser.tasklet.CreateActivationActionsTasklet;
import com.tinyquest.iam.batch.syncuser.tasklet.DetectTerminationTasklet;
import com.tinyquest.iam.batch.syncuser.tasklet.LogActionHistoryTasklet;
import com.tinyquest.iam.batch.syncuser.writer.SyncUserItemWriter;
import com.tinyquest.iam.dto.EmployeeData;
import com.tinyquest.iam.dto.ProcessedEmployee;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class SyncUserBatchConfig {

    private final SyncUserItemReader syncUserItemReader;
    private final SyncUserItemProcessor syncUserItemProcessor;
    private final SyncUserItemWriter syncUserItemWriter;
    private final CreateActivationActionsTasklet createActivationActionsTasklet;
    private final DetectTerminationTasklet detectTerminationTasklet;
    private final LogActionHistoryTasklet logActionHistoryTasklet;

    public SyncUserBatchConfig(SyncUserItemReader syncUserItemReader,
                               SyncUserItemProcessor syncUserItemProcessor,
                               SyncUserItemWriter syncUserItemWriter,
                               CreateActivationActionsTasklet createActivationActionsTasklet,
                               DetectTerminationTasklet detectTerminationTasklet,
                               LogActionHistoryTasklet logActionHistoryTasklet) {
        this.syncUserItemReader = syncUserItemReader;
        this.syncUserItemProcessor = syncUserItemProcessor;
        this.syncUserItemWriter = syncUserItemWriter;
        this.createActivationActionsTasklet = createActivationActionsTasklet;
        this.detectTerminationTasklet = detectTerminationTasklet;
        this.logActionHistoryTasklet = logActionHistoryTasklet;
    }

    @Bean
    public JobExecutionDecider activationDecider() {
        return new ActivationDecider();
    }

    @Bean
    public JobExecutionDecider terminationDecider() {
        return new TerminationDecider();
    }

    @Bean
    public JobExecutionDecider logHistoryDecider() {
        return new LogHistoryDecider();
    }

    @Bean
    public Step syncUserStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("syncUserStep", jobRepository)
                .<EmployeeData, ProcessedEmployee>chunk(10, transactionManager)
                .reader(syncUserItemReader)
                .processor(syncUserItemProcessor)
                .writer(syncUserItemWriter)
                .build();
    }

    @Bean
    public Step createActivationActionsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("createActivationActionsStep", jobRepository)
                .tasklet(createActivationActionsTasklet, transactionManager)
                .build();
    }

    @Bean
    public Step detectTerminationStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("detectTerminationStep", jobRepository)
                .tasklet(detectTerminationTasklet, transactionManager)
                .build();
    }

    @Bean
    public Step logActionHistoryStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("logActionHistoryStep", jobRepository)
                .tasklet(logActionHistoryTasklet, transactionManager)
                .build();
    }

    @Bean
    public Job syncUserJob(JobRepository jobRepository,
                           Step syncUserStep,
                           Step createActivationActionsStep,
                           Step detectTerminationStep,
                           Step logActionHistoryStep,
                           JobExecutionDecider activationDecider,
                           JobExecutionDecider terminationDecider,
                           JobExecutionDecider logHistoryDecider) {

        // Flow for logging
        Flow logFlow = new FlowBuilder<Flow>("logFlow")
                .start(logHistoryDecider)
                .on(CustomFlowStatus.CONTINUE.getName()).to(logActionHistoryStep)
                .from(logHistoryDecider).on(CustomFlowStatus.SKIP.getName()).end()
                .build();

        // Flow for termination
        Flow terminationFlow = new FlowBuilder<Flow>("terminationFlow")
                .start(terminationDecider)
                .on(CustomFlowStatus.CONTINUE.getName()).to(detectTerminationStep).next(logFlow)
                .from(terminationDecider).on(CustomFlowStatus.SKIP.getName()).to(logFlow)
                .build();

        // Main flow
        return new JobBuilder("syncUserJob", jobRepository)
                .start(syncUserStep)
                .next(activationDecider)
                    .from(activationDecider).on(CustomFlowStatus.CONTINUE.getName()).to(createActivationActionsStep)
                .next(terminationFlow)
                    .from(activationDecider).on(CustomFlowStatus.SKIP.getName()).to(terminationFlow)
                .end()
                .build();
    }
}
