package com.hk.workflow.service.approval;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.model.WorkflowTaskResult;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowOperationLog;
import com.hk.workflow.flowable.FlowableQueryAdapter;
import com.hk.workflow.flowable.FlowableQueryAdapter.WorkflowTaskSnapshot;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import com.hk.workflow.service.IWorkflowOperationLogService;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionFactory;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * 统一任务动作中心事务执行器。
 *
 * @author hk
 * @date 2026-10-13 15:06:19
 */
@Service
public class WorkflowActionExecutor {

    private final IWorkflowApplicationService applicationService;
    private final IWorkflowOperationLogService operationLogService;
    private final IWorkflowEventOutboxService outboxService;
    private final WorkflowTaskActionFactory actionFactory;
    private final FlowableQueryAdapter queryAdapter;
    private final WorkflowNodePolicyService nodePolicyService;

    /**
     * 创建任务动作执行器。
     *
     * @param applicationService  申请持久化服务
     * @param operationLogService 操作日志持久化服务
     * @param outboxService       事件发件箱业务服务
     * @param actionFactory       任务动作策略工厂
     * @param queryAdapter        Flowable 引擎查询适配器
     * @param nodePolicyService   节点动作策略服务
     */
    public WorkflowActionExecutor(IWorkflowApplicationService applicationService,
                                  IWorkflowOperationLogService operationLogService,
                                  IWorkflowEventOutboxService outboxService,
                                  WorkflowTaskActionFactory actionFactory,
                                  FlowableQueryAdapter queryAdapter,
                                  WorkflowNodePolicyService nodePolicyService) {
        this.applicationService = applicationService;
        this.operationLogService = operationLogService;
        this.outboxService = outboxService;
        this.actionFactory = actionFactory;
        this.queryAdapter = queryAdapter;
        this.nodePolicyService = nodePolicyService;
    }

    /**
     * 判断必要的文本参数是否为空。
     *
     * @param value 待校验文本
     * @return 是否为空或只包含空白字符
     */
    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 校验动作专属参数并在中心事务内只执行一次。
     *
     * @param command  统一动作命令
     * @param operator 当前操作人
     * @return 动作最终结果
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkflowTaskResult execute(WorkflowTaskActionCommand command, WorkflowOperator operator) {
        if (command == null || command.action() == null || isBlank(command.applicationId())
                || isBlank(command.taskId()) || isBlank(command.actionId()) || command.expectedVersion() == null) {
            throw new ServiceException("任务动作缺少必要参数");
        }
        WorkflowTaskActionStrategy strategy = actionFactory.require(command.action());
        strategy.validate(command);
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
        WorkflowTaskSnapshot task = queryAdapter.findTask(command.taskId());
        if (task == null || !application.getProcessInstanceId().equals(task.processInstanceId())) {
            throw new ServiceException("工作流任务不存在或不属于当前申请");
        }
        if (!queryAdapter.canComplete(command.taskId(), operator.userId())) {
            throw new ServiceException("当前用户不是任务办理人或候选人");
        }
        nodePolicyService.validate(application, task.nodeCode(), command);
        WorkflowOperationLog operationLog = operationLogService.insertActionBarrier(
                application, command, operator, task.nodeCode());
        strategy.execute(command, application.getProcessInstanceId());
        boolean running = queryAdapter.isProcessRunning(application.getProcessInstanceId());
        WorkflowApplicationStatus status;
        if (Set.of(WorkflowAction.RETURN_TO_STARTER, WorkflowAction.RETURN_TO_NODE,
                WorkflowAction.REJECT_RETURN).contains(command.action())) {
            status = WorkflowApplicationStatus.RETURNED;
        } else if (command.action() == WorkflowAction.REJECT_END && !running) {
            status = WorkflowApplicationStatus.REJECTED;
        } else {
            status = running ? WorkflowApplicationStatus.APPROVING : WorkflowApplicationStatus.APPROVED;
        }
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
        WorkflowTaskResult result = new WorkflowTaskResult(String.valueOf(application.getId()), command.taskId(),
                WorkflowApplicationStatus.valueOf(application.getStatus()), application.getVersion(), false);
        operationLogService.updateActionResult(operationLog, result);
        return result;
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
}
