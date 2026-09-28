package com.hk.workflow.service.approval;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.service.event.WorkflowEventOutboxService;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.model.WorkflowTaskResult;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowOperationLog;
import com.hk.workflow.domain.port.WorkflowEngineQueryPort;
import com.hk.workflow.domain.port.WorkflowTaskPort;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * 统一任务动作中心事务执行器。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowActionExecutor {

    private final IWorkflowApplicationService applicationService;
    private final IWorkflowOperationLogService operationLogService;
    private final WorkflowEventOutboxService outboxService;
    private final WorkflowTaskPort taskPort;
    private final WorkflowEngineQueryPort queryPort;
    private final WorkflowNodePolicyService nodePolicyService;

    /**
     * 创建任务动作执行器。
     *
     * @param applicationService 申请持久化服务
     * @param operationLogService 操作日志持久化服务
     * @param outboxService 事件发件箱应用服务
     * @param taskPort 任务状态变更端口
     * @param queryPort 引擎查询端口
     * @param nodePolicyService 节点动作策略服务
     */
    public WorkflowActionExecutor(IWorkflowApplicationService applicationService,
                                  IWorkflowOperationLogService operationLogService,
                                  WorkflowEventOutboxService outboxService,
                                  WorkflowTaskPort taskPort,
                                  WorkflowEngineQueryPort queryPort,
                                  WorkflowNodePolicyService nodePolicyService) {
        this.applicationService = applicationService;
        this.operationLogService = operationLogService;
        this.outboxService = outboxService;
        this.taskPort = taskPort;
        this.queryPort = queryPort;
        this.nodePolicyService = nodePolicyService;
    }

    /**
     * 校验动作专属参数并在中心事务内只执行一次。
     *
     * @param command 统一动作命令
     * @param operator 当前操作人
     * @return 动作最终结果
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkflowTaskResult execute(WorkflowTaskActionCommand command, WorkflowOperator operator) {
        validateCommand(command);
        WorkflowApplication application = applicationService.getByIdForUpdate(Long.valueOf(command.applicationId()));
        if (application == null) {
            throw new ServiceException("工作流申请不存在");
        }
        WorkflowTaskResult committed = operationLogService.findCommittedResult(command);
        if (committed != null) {
            return committed;
        }
        if (!command.expectedVersion().equals(application.getVersion())) {
            throw new ServiceException("工作流申请版本已变化，请刷新后重试");
        }
        WorkflowEngineQueryPort.WorkflowTaskSnapshot task = queryPort.findTask(command.taskId());
        if (task == null || !application.getProcessInstanceId().equals(task.processInstanceId())) {
            throw new ServiceException("工作流任务不存在或不属于当前申请");
        }
        if (!queryPort.canComplete(command.taskId(), operator.userId())) {
            throw new ServiceException("当前用户不是任务办理人或候选人");
        }
        nodePolicyService.validate(application, task.nodeCode(), command);
        WorkflowOperationLog operationLog = operationLogService.insertActionBarrier(
                application, command, operator, task.nodeCode());
        applyEngineAction(application, command);
        boolean running = queryPort.isProcessRunning(application.getProcessInstanceId());
        WorkflowApplicationStatus status = resolveStatus(command.action(), running);
        application.setStatus(status.name());
        if (status == WorkflowApplicationStatus.RETURNED) {
            application.setReturnCount(application.getReturnCount() + 1);
            application.setReturnTargetNode(command.targetNodeCode());
        }
        if (Set.of(WorkflowApplicationStatus.APPROVED, WorkflowApplicationStatus.REJECTED).contains(status)) {
            application.setFinishedAt(new Date());
        }
        applicationService.updateApprovalState(application);
        if (status == WorkflowApplicationStatus.APPROVED) {
            appendCompletionEvent(application, command, operator, WorkflowEventType.PROCESS_APPROVED);
        } else if (status == WorkflowApplicationStatus.REJECTED) {
            appendCompletionEvent(application, command, operator, WorkflowEventType.PROCESS_REJECTED);
        }
        WorkflowTaskResult result = result(application, command.taskId(), false);
        operationLogService.updateActionResult(operationLog, result);
        return result;
    }

    private void applyEngineAction(WorkflowApplication application, WorkflowTaskActionCommand command) {
        switch (command.action()) {
            case APPROVE -> taskPort.approve(command.taskId(), Map.of("workflowDecision", "APPROVE"));
            case REJECT_END -> taskPort.approve(command.taskId(), Map.of("workflowDecision", "REJECT"));
            case RETURN_TO_STARTER, RETURN_TO_NODE, REJECT_RETURN ->
                    taskPort.returnTo(application.getProcessInstanceId(), command.targetNodeCode());
            case TRANSFER -> taskPort.transfer(command.taskId(), command.targetUserIds().get(0));
            case DELEGATE -> taskPort.delegate(command.taskId(), command.targetUserIds().get(0));
            case RESOLVE_DELEGATION -> taskPort.resolveDelegation(command.taskId(), Map.of());
            default -> throw new ServiceException("该动作不属于任务审批入口: " + command.action());
        }
    }

    /**
     * 为流程终态追加业务回调事件。
     *
     * @param application 流程申请
     * @param command     审批命令
     * @param operator    当前操作人
     * @param eventType   流程终态事件类型
     */
    private void appendCompletionEvent(WorkflowApplication application, WorkflowTaskActionCommand command,
                                       WorkflowOperator operator, WorkflowEventType eventType) {
        outboxService.enqueueCompletion(application, eventType, command.taskId(),
                operator.userId(), command.action(), Map.of());
    }

    private static WorkflowApplicationStatus resolveStatus(WorkflowAction action, boolean running) {
        if (Set.of(WorkflowAction.RETURN_TO_STARTER, WorkflowAction.RETURN_TO_NODE,
                WorkflowAction.REJECT_RETURN).contains(action)) {
            return WorkflowApplicationStatus.RETURNED;
        }
        if (action == WorkflowAction.REJECT_END && !running) {
            return WorkflowApplicationStatus.REJECTED;
        }
        return running ? WorkflowApplicationStatus.APPROVING : WorkflowApplicationStatus.APPROVED;
    }

    private static void validateCommand(WorkflowTaskActionCommand command) {
        if (command == null || command.action() == null || isBlank(command.applicationId())
                || isBlank(command.taskId()) || isBlank(command.actionId()) || command.expectedVersion() == null) {
            throw new ServiceException("任务动作缺少必要参数");
        }
        if (Set.of(WorkflowAction.RETURN_TO_STARTER, WorkflowAction.RETURN_TO_NODE,
                WorkflowAction.REJECT_RETURN).contains(command.action()) && isBlank(command.targetNodeCode())) {
            throw new ServiceException("退回动作必须指定目标节点");
        }
        if (Set.of(WorkflowAction.TRANSFER, WorkflowAction.DELEGATE).contains(command.action())
                && command.targetUserIds().size() != 1) {
            throw new ServiceException("转办或委派必须且只能指定一个目标用户");
        }
    }

    private static WorkflowTaskResult result(WorkflowApplication application, String taskId, boolean hit) {
        return new WorkflowTaskResult(String.valueOf(application.getId()), taskId,
                WorkflowApplicationStatus.valueOf(application.getStatus()), application.getVersion(), hit);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
