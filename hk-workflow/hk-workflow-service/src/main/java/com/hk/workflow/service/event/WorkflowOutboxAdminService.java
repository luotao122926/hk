package com.hk.workflow.service.event;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.enums.WorkflowOutboxStatus;
import com.hk.workflow.domain.dto.WorkflowEventOutboxDTO;
import com.hk.workflow.domain.vo.WorkflowEventOutboxVO;
import com.hk.workflow.config.WorkflowOutboxProperties;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 工作流事件发件箱管理服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowOutboxAdminService {

    private final IWorkflowEventOutboxService outboxService;
    private final WorkflowOutboxDispatchService dispatchService;
    private final WorkflowOutboxProperties properties;

    /**
     * 创建发件箱管理服务。
     *
     * @param outboxService 发件箱持久化服务
     * @param dispatchService 回调投递服务
     * @param properties Outbox 配置
     */
    public WorkflowOutboxAdminService(IWorkflowEventOutboxService outboxService,
                                      WorkflowOutboxDispatchService dispatchService,
                                      WorkflowOutboxProperties properties) {
        this.outboxService = outboxService;
        this.dispatchService = dispatchService;
        this.properties = properties;
    }

    /**
     * 查询发件箱记录。
     *
     * @param queryDto 查询条件
     * @return 发件箱响应列表
     */
    public List<WorkflowEventOutboxVO> list(WorkflowEventOutboxDTO queryDto) {
        return outboxService.selectList(queryDto);
    }

    /**
     * 直接重新投递尚未完成的事件。
     *
     * @param id 发件箱记录标识
     */
    public void retry(Long id) {
        WorkflowEventOutbox outbox = outboxService.getById(id);
        if (outbox == null) {
            throw new ServiceException("工作流事件不存在");
        }
        if (!List.of(WorkflowOutboxStatus.PENDING.name(), WorkflowOutboxStatus.PROCESSING.name(),
                WorkflowOutboxStatus.RETRY.name(), WorkflowOutboxStatus.DEAD.name()).contains(outbox.getStatus())) {
            throw new ServiceException("只有尚未完成的工作流回调可以人工重投");
        }
        if (!properties.isEnabledRetry()) {
            throw new ServiceException("工作流回调重试功能未启用");
        }
        dispatchService.dispatch(outbox);
    }
}
