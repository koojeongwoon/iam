package com.tinyquest.iam.batch.syncuser.decider;

import com.tinyquest.iam.batch.syncuser.config.CustomFlowStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;

public class TerminationDecider implements JobExecutionDecider {

    @Override
    public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {
        int terminationCount = jobExecution.getExecutionContext().getInt("terminationCount", 0);

        if (terminationCount > 0) {
            return CustomFlowStatus.CONTINUE;
        } else {
            return CustomFlowStatus.SKIP;
        }
    }
}
