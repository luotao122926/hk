package com.hk.workflow.service.assignee;

import com.hk.workflow.constant.WorkflowModelConstants;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.assignee.ApprovalAssigneeRuleRegistry;
import com.hk.workflow.domain.assignee.ApprovalRuleContext;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import com.hk.workflow.core.support.WorkflowDataCodec;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 按申请发布版本和节点配置解析运行时审批人。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowAssigneeResolutionService {

    private final IWorkflowApplicationService applicationService;
    private final IWorkflowProcessVersionService processVersionService;
    private final ApprovalAssigneeRuleRegistry ruleRegistry;
    private final IWorkflowApplicationDataService dataService;

    /**
     * 创建审批人解析服务。
     *
     * @param applicationService 申请持久化服务
     * @param processVersionService 流程版本持久化服务
     * @param ruleRegistry 核心规则注册中心
     * @param dataService 申请字段数据服务
     */
    public WorkflowAssigneeResolutionService(IWorkflowApplicationService applicationService,
                                             IWorkflowProcessVersionService processVersionService,
                                             ApprovalAssigneeRuleRegistry ruleRegistry,
                                             IWorkflowApplicationDataService dataService) {
        this.applicationService = applicationService;
        this.processVersionService = processVersionService;
        this.ruleRegistry = ruleRegistry;
        this.dataService = dataService;
    }

    /**
     * 解析指定节点审批人。
     *
     * @param applicationId 申请标识
     * @param nodeCode 节点编码
     * @return 审批人标识
     */
    public List<String> resolve(String applicationId, String nodeCode) {
        if (applicationId == null || applicationId.isBlank()) {
            throw new ServiceException("流程实例缺少 applicationId 变量");
        }
        WorkflowApplication application = applicationService.getById(Long.valueOf(applicationId));
        if (application == null) {
            throw new ServiceException("工作流申请不存在");
        }
        WorkflowProcessVersion processVersion = processVersionService.getById(application.getProcessVersionId());
        if (processVersion == null) {
            throw new ServiceException("申请发布的流程版本不存在");
        }
        JSONObject model = WorkflowProcessModelSupport.parse(processVersion.getModelJson());
        JSONObject node = WorkflowProcessModelSupport.findNode(model, nodeCode);
        if (node == null || node.getString(WorkflowModelConstants.ASSIGNEE_RULE_CODE) == null) {
            throw new ServiceException("流程节点未配置审批人规则: " + nodeCode);
        }
        ApprovalRuleCode ruleCode;
        try {
            ruleCode = ApprovalRuleCode.valueOf(node.getString(WorkflowModelConstants.ASSIGNEE_RULE_CODE));
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("流程节点审批人规则无效: " + nodeCode);
        }
        Map<String, Object> data = WorkflowDataCodec.decode(dataService.readSnapshot(application.getId()), false);
        String selectionsJson = application.getStarterSelectionsJson();
        Map<String, List<String>> selections = selectionsJson == null || selectionsJson.isBlank() ? Map.of()
                : JSON.parseObject(selectionsJson, new TypeReference<>() { });
        ApprovalRuleContext context = new ApprovalRuleContext(
                String.valueOf(application.getId()), application.getApplicantId(), application.getApplicantDeptId(),
                data, selections);
        JSONObject parameters = WorkflowProcessModelSupport.ruleParams(node);
        return ruleRegistry.resolve(ruleCode, context, parameters == null ? Map.of() : parameters);
    }

}
