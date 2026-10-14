package com.hk.workflow.domain.vo;

import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.WorkflowDataNode;

import java.util.List;
import java.util.Map;

/**
 * 工作流申请详情聚合响应。
 *
 * @param applicationId     申请标识
 * @param businessType      业务类型
 * @param businessId        全局业务标识
 * @param title             标题
 * @param status            状态
 * @param applicantId       申请人标识
 * @param applicantName     申请人名称
 * @param applicantDeptId   申请人部门标识
 * @param processVersionId  流程版本标识
 * @param processVersionNo  流程版本号
 * @param detailPageCode    已注册的专用详情页面编码
 * @param fields            字段配置及存储、展示值树
 * @param data              原始表单数据
 * @param displayData       展示值快照
 * @param fieldPermissions  当前字段权限
 * @param currentTasks      当前任务
 * @param timeline          审批时间线
 * @param availableActions  当前可用动作
 * @param actionableTaskId  当前可用动作对应的可办理任务标识
 * @param version           申请乐观锁版本
 * @param approvalPath      该申请冻结版本的完整审批路径和实际节点状态
 * @author hk
 * @date 2026-10-09 10:20:43
 */
public record WorkflowApplicationDetailVO(
        String applicationId, String businessType, String businessId, String title,
        WorkflowApplicationStatus status, String applicantId, String applicantName, String applicantDeptId,
        Long processVersionId, Integer processVersionNo,
        String detailPageCode, List<WorkflowDataNode> fields,
        Map<String, Object> data, Map<String, Object> displayData,
        Map<String, String> fieldPermissions,
        List<WorkflowCurrentTaskVO> currentTasks,
        List<WorkflowTimelineItemVO> timeline, List<WorkflowAction> availableActions,
        String actionableTaskId, Integer version, WorkflowApprovalPathVO approvalPath) {
}
