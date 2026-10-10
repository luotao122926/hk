package com.hk.workflow.domain.vo;

import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;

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
 * @param formVersionId     表单版本标识
 * @param formVersionNo     表单版本号
 * @param processVersionId  流程版本标识
 * @param processVersionNo  流程版本号
 * @param formSchema        冻结表单结构
 * @param detailLayout      冻结详情布局
 * @param data              原始表单数据
 * @param displayData       展示值快照
 * @param fieldPermissions  当前字段权限
 * @param currentTasks      当前任务
 * @param timeline          审批时间线
 * @param availableActions  当前可用动作
 * @param actionableTaskId  当前可用动作对应的可办理任务标识
 * @param version           申请乐观锁版本
 * @author hk
 * @date 2026-10-09 10:20:43
 */
public record WorkflowApplicationDetailVO(
        String applicationId, String businessType, String businessId, String title,
        WorkflowApplicationStatus status, String applicantId, String applicantName, String applicantDeptId,
        Long formVersionId, Integer formVersionNo, Long processVersionId, Integer processVersionNo,
        Map<String, Object> formSchema, Map<String, Object> detailLayout,
        Map<String, Object> data, Map<String, Object> displayData,
        Map<String, String> fieldPermissions,
        List<WorkflowCurrentTaskVO> currentTasks,
        List<WorkflowTimelineItemVO> timeline, List<WorkflowAction> availableActions,
        String actionableTaskId, Integer version) {
}
