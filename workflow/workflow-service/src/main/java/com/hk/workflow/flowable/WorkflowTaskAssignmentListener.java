package com.hk.workflow.flowable;

import com.hk.workflow.constant.WorkflowNotificationConstants;
import com.hk.workflow.constant.WorkflowRuntimeConstants;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.notification.WorkflowNotificationMessage;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.approval.WorkflowNodePolicyService;
import com.hk.workflow.service.assignee.WorkflowAssigneeResolutionService;
import com.hk.workflow.service.notification.WorkflowNotificationPublisher;
import org.flowable.task.service.delegate.DelegateTask;
import org.flowable.task.service.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Flowable 任务创建时的核心审批人分配监听器。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component(WorkflowRuntimeConstants.ASSIGNMENT_LISTENER_BEAN)
public class WorkflowTaskAssignmentListener implements TaskListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowTaskAssignmentListener.class);

    private final IWorkflowApplicationService applicationService;
    private final WorkflowAssigneeResolutionService resolutionService;
    private final WorkflowNodePolicyService nodePolicyService;
    private final WorkflowNotificationPublisher notificationPublisher;

    /**
     * 创建任务审批人分配监听器。
     *
     * @param applicationService    申请持久化服务
     * @param resolutionService     审批人解析服务
     * @param nodePolicyService     节点策略服务
     * @param notificationPublisher 通知发布服务
     */
    public WorkflowTaskAssignmentListener(IWorkflowApplicationService applicationService,
                                          WorkflowAssigneeResolutionService resolutionService,
                                          WorkflowNodePolicyService nodePolicyService,
                                          WorkflowNotificationPublisher notificationPublisher) {
        this.applicationService = applicationService;
        this.resolutionService = resolutionService;
        this.nodePolicyService = nodePolicyService;
        this.notificationPublisher = notificationPublisher;
    }

    /**
     * 分配任务办理人并发送节点进入通知。
     *
     * @param delegateTask 新创建的 Flowable 任务
     */
    @Override
    public void notify(DelegateTask delegateTask) {
        Object applicationId = delegateTask.getVariable(WorkflowRuntimeConstants.APPLICATION_ID);
        String applicationIdValue = String.valueOf(applicationId);
        List<String> users = resolutionService.resolve(applicationIdValue, delegateTask.getTaskDefinitionKey());
        if (users.size() == 1) {
            delegateTask.setAssignee(users.get(0));
        } else {
            delegateTask.setAssignee(null);
            delegateTask.addCandidateUsers(users);
        }
        publishEnterNotification(delegateTask, applicationIdValue, users);
    }

    /**
     * 尽力发送节点进入通知，任何通知异常均不得影响任务创建。
     *
     * @param delegateTask       新创建的 Flowable 任务
     * @param applicationIdValue 申请标识
     * @param users              已解析审批人
     */
    private void publishEnterNotification(DelegateTask delegateTask, String applicationIdValue,
                                          List<String> users) {
        try {
            WorkflowApplication application = applicationService.getById(Long.valueOf(applicationIdValue));
            if (application == null) {
                LOGGER.warn("审批任务通知对应的申请不存在，applicationId={}，taskId={}",
                        applicationIdValue, delegateTask.getId());
                return;
            }
            String eventId = WorkflowNotificationConstants.TASK_CREATED + ":" + delegateTask.getProcessInstanceId() + ":" + delegateTask.getId();
            nodePolicyService.resolveEnterNotificationChannels(application, delegateTask.getTaskDefinitionKey())
                    .ifPresent(channels -> notificationPublisher.publish(new WorkflowNotificationMessage(
                            application.getId(), eventId, WorkflowNotificationConstants.TASK_CREATED, users, application.getTitle(),
                            "您有一条新的流程审批任务", channels)));
        } catch (RuntimeException exception) {
            LOGGER.warn("审批任务进入通知处理失败，applicationId={}，taskId={}",
                    applicationIdValue, delegateTask.getId(), exception);
        }
    }
}
