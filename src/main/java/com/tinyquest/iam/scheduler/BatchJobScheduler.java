package com.tinyquest.iam.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchJobScheduler {

    private static final Logger log = LoggerFactory.getLogger(BatchJobScheduler.class);

    private final JobLauncher jobLauncher;
    private final Job syncUserJob;

    public BatchJobScheduler(JobLauncher jobLauncher, Job syncUserJob) {
        this.jobLauncher = jobLauncher;
        this.syncUserJob = syncUserJob;
    }

    @Scheduled(cron = "0 */3 * * * ?")
    public void runSyncUserJob() {
        log.info("Scheduler is triggering the syncUserJob...");
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            jobLauncher.run(syncUserJob, jobParameters);
        } catch (Exception e) {
            log.error("Batch job failed to run.", e);
        }
    }
}
