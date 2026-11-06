package com.hk.workflow.flowable;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.constant.WorkflowNotificationConstants;
import com.hk.workflow.constant.WorkflowRuntimeConstants;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.notification.WorkflowNotificationMessage;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.approval.WorkflowNodePolicyService;
import com.hk.workflow.service.assignee.WorkflowAssigneeResolutionService;
import com.hk.workflow.service.notification.WorkflowNotificationPublisher;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Flowable 抄送节点同步通知委托。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component(WorkflowRuntimeConstants.CC_DELEGATE_BEAN)
public class WorkflowCcTaskDelegate implements JavaDelegate {

    private final IWorkflowApplicationService applicationService;
    private final WorkflowAssigneeResolutionService resolutionService;
    private final WorkflowNodePolicyService nodePolicyService;
    private final WorkflowNotificationPublisher notificationPublisher;

    /**
     * 创建抄送节点委托。
     *
     * @param applicationService    申请持久化服务
     * @param resolutionService     审批人解析服务
     * @param nodePolicyService     节点策略服务
     * @param notificationPublisher 通知发布服务
     */
    public WorkflowCcTaskDelegate(IWorkflowApplicationService applicationService,
                                  WorkflowAssigneeResolutionService resolutionService,
                                  WorkflowNodePolicyService nodePolicyService,
                                  WorkflowNotificationPublisher notificationPublisher) {
        this.applicationService = applicationService;
        this.resolutionService = resolutionService;
        this.nodePolicyService = nodePolicyService;
        this.notificationPublisher = notificationPublisher;
    }

    /**
     * 解析抄送接收人，并注册事务提交后的尽力通知。
     *
     * @param execution Flowable 执行上下文
     */
    @Override
    public void execute(DelegateExecution execution) {
        String applicationId = String.valueOf(execution.getVariable(WorkflowRuntimeConstants.APPLICATION_ID));
        WorkflowApplication application = applicationService.getById(Long.valueOf(applicationId));
        if (application == null) {
            throw new ServiceException("抄送节点对应的工作流申请不存在");
        }
        List<String> receivers = resolutionService.resolve(applicationId, execution.getCurrentActivityId());
        String eventId = WorkflowNotificationConstants.CC + ":" + execution.getProcessInstanceId() + ":" + execution.getCurrentActivityId();
        nodePolicyService.resolveEnterNotificationChannels(application, execution.getCurrentActivityId())
                .ifPresent(channels -> notificationPublisher.publish(new WorkflowNotificationMessage(
                        application.getId(), eventId, WorkflowNotificationConstants.CC, receivers, application.getTitle(),
                        "您收到一条流程抄送通知", channels)));
    }
}
