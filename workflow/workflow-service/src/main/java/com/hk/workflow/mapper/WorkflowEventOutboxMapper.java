package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowEventOutbox;

/**
 * 工作流事件发件箱数据访问层。
 *
 * @author hk
 * @date 2026-09-23 10:30:00
 */
public interface WorkflowEventOutboxMapper extends BatchMapper<WorkflowEventOutbox> {
}
