package com.hk.workflow.service.assignee;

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
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 按申请冻结版本和节点配置解析运行时审批人。
 *
 * @author hk
 */
@Service
public class WorkflowAssigneeResolutionService {

    private final IWorkflowApplicationService applicationService;
    private final IWorkflowProcessVersionService processVersionService;
    private final ApprovalAssigneeRuleRegistry ruleRegistry;

    /**
     * 创建审批人解析服务。
     *
     * @param applicationService 申请持久化服务
     * @param processVersionService 流程版本持久化服务
     * @param ruleRegistry 核心规则注册中心
     */
    public WorkflowAssigneeResolutionService(IWorkflowApplicationService applicationService,
                                             IWorkflowProcessVersionService processVersionService,
                                             ApprovalAssigneeRuleRegistry ruleRegistry) {
        this.applicationService = applicationService;
        this.processVersionService = processVersionService;
        this.ruleRegistry = ruleRegistry;
    }

    /**
     * 解析指定节点审批人。
     *
     * @param applicationId 申请标识
     * @param nodeCode 节点编码
     * @return 审批人标识
     */
    public List<String> resolve(String applicationId, String nodeCode) {
        WorkflowApplication application = requireApplication(applicationId);
        WorkflowProcessVersion processVersion = processVersionService.getById(application.getProcessVersionId());
        if (processVersion == null) {
            throw new ServiceException("申请冻结的流程版本不存在");
        }
        JSONObject model = WorkflowProcessModelSupport.parse(processVersion.getModelJson());
        JSONObject node = WorkflowProcessModelSupport.findNode(model, nodeCode);
        if (node == null || node.getString("assigneeRuleCode") == null) {
            throw new ServiceException("流程节点未配置审批人规则: " + nodeCode);
        }
        ApprovalRuleCode ruleCode;
        try {
            ruleCode = ApprovalRuleCode.valueOf(node.getString("assigneeRuleCode"));
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("流程节点审批人规则无效: " + nodeCode);
        }
        ApprovalRuleContext context = new ApprovalRuleContext(
                String.valueOf(application.getId()), application.getApplicantId(), application.getApplicantDeptId(),
                parseMap(application.getDataJson()), parseSelections(application.getStarterSelectionsJson()));
        JSONObject parameters = WorkflowProcessModelSupport.ruleParams(node);
        return ruleRegistry.resolve(ruleCode, context, parameters == null ? Map.of() : parameters);
    }

    private WorkflowApplication requireApplication(String applicationId) {
        if (applicationId == null || applicationId.isBlank()) {
            throw new ServiceException("流程实例缺少 applicationId 变量");
        }
        WorkflowApplication application = applicationService.getById(Long.valueOf(applicationId));
        if (application == null) {
            throw new ServiceException("工作流申请不存在");
        }
        return application;
    }

    private static Map<String, Object> parseMap(String json) {
        return json == null || json.isBlank() ? Map.of()
                : JSON.parseObject(json, new TypeReference<>() { });
    }

    private static Map<String, List<String>> parseSelections(String json) {
        return json == null || json.isBlank() ? Map.of()
                : JSON.parseObject(json, new TypeReference<>() { });
    }
}
