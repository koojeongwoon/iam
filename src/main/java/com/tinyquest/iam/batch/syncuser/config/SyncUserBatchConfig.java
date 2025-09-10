package com.tinyquest.iam.batch.syncuser.config;

import com.tinyquest.iam.batch.syncuser.processor.SyncUserItemProcessor;
import com.tinyquest.iam.batch.syncuser.reader.SyncUserItemReader;
import com.tinyquest.iam.batch.syncuser.writer.SyncUserItemWriter;
import com.tinyquest.iam.dto.EmployeeData;
import com.tinyquest.iam.dto.ProcessedEmployee;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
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

    public SyncUserBatchConfig(SyncUserItemReader syncUserItemReader, SyncUserItemProcessor syncUserItemProcessor, SyncUserItemWriter syncUserItemWriter) {
        this.syncUserItemReader = syncUserItemReader;
        this.syncUserItemProcessor = syncUserItemProcessor;
        this.syncUserItemWriter = syncUserItemWriter;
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
    public Job syncUserJob(JobRepository jobRepository, Step syncUserStep) {
        return new JobBuilder("syncUserJob", jobRepository)
                .start(syncUserStep)
                .build();
    }
}
