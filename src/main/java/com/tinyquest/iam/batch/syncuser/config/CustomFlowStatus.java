package com.tinyquest.iam.batch.syncuser.config;

import org.springframework.batch.core.job.flow.FlowExecutionStatus;

/**
 * Spring Batch의 기본 상태 외에 사용되는 커스텀 상태들을 정의합니다.
 * Enum처럼 사용하여 타입 안정성과 코드 가독성을 높입니다.
 */
public final class CustomFlowStatus {

    /**
     * 비공개 생성자로 인스턴스화 방지
     */
    private CustomFlowStatus() {}

    public static final FlowExecutionStatus CONTINUE = new FlowExecutionStatus("CONTINUE");
    public static final FlowExecutionStatus SKIP = new FlowExecutionStatus("SKIP");
}
