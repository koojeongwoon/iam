package com.tinyquest.iam.batch.syncuser.decider;

import com.tinyquest.iam.batch.syncuser.config.CustomFlowStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;

public class LogHistoryDecider implements JobExecutionDecider {

    @Override
    public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {
        int newEmployeeCount = jobExecution.getExecutionContext().getInt("newEmployeeCount", 0);
        int terminationCount = jobExecution.getExecutionContext().getInt("terminationCount", 0);

        if (newEmployeeCount > 0 || terminationCount > 0) {
            return CustomFlowStatus.CONTINUE;
        } else {
            return CustomFlowStatus.SKIP;
        }
    }
}
