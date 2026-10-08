package com.hk.workflow.flowable;

import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.process.WorkflowBranchConditionSupport;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Component;

/**
 * 从申请冻结版本读取分支条件并进行受控计算。
 *
 * @author hk
 * @date 2026-10-08 15:10:00
 */
@Component("workflowBranchConditionResolver")
public class WorkflowBranchConditionResolver {

    private final IWorkflowApplicationService applicationService;
    private final IWorkflowProcessVersionService processVersionService;
    private final IWorkflowFormVersionService formVersionService;

    /**
     * 创建运行时分支条件解析器。
     *
     * @param applicationService 申请持久化服务
     * @param processVersionService 流程版本服务
     * @param formVersionService 表单版本服务
     */
    public WorkflowBranchConditionResolver(IWorkflowApplicationService applicationService,
                                           IWorkflowProcessVersionService processVersionService,
                                           IWorkflowFormVersionService formVersionService) {
        this.applicationService = applicationService;
        this.processVersionService = processVersionService;
        this.formVersionService = formVersionService;
    }

    /**
     * 计算指定连线是否符合申请表单数据。
     *
     * @param execution 流程执行上下文
     * @param source 连线起始节点
     * @param target 连线目标节点
     * @return 分支是否匹配
     * @throws ServiceException 申请或冻结版本不存在时抛出
     */
    public boolean matches(DelegateExecution execution, String source, String target) {
        WorkflowApplication application = applicationService.getById(String.valueOf(execution.getVariable("applicationId")));
        if (application == null) {
            throw new ServiceException("分支条件对应的工作流申请不存在");
        }
        WorkflowProcessVersion version = processVersionService.getById(application.getProcessVersionId());
        if (version == null) {
            throw new ServiceException("申请冻结的流程版本不存在");
        }
        JSONObject model = WorkflowProcessModelSupport.parse(version.getModelJson());
        for (Object value : model.getJSONArray("edges")) {
            JSONObject edge = value instanceof JSONObject object ? object : JSONObject.from(value);
            if (source.equals(edge.getString("source")) && target.equals(edge.getString("target"))) {
                JSONObject data = JSONObject.parseObject(application.getDataJson());
                JSONObject condition = edge.getJSONObject("condition");
                WorkflowFormVersion form = formVersionService.getById(application.getFormVersionId());
                if (form == null) {
                    throw new ServiceException("申请冻结的表单版本不存在");
                }
                JSONObject fieldMetadata = null;
                for (Object fieldValue : JSONObject.parseObject(form.getFormSchemaJson()).getJSONArray("fields")) {
                    JSONObject field = fieldValue instanceof JSONObject object ? object : JSONObject.from(fieldValue);
                    if (condition != null && condition.getString("field").equals(field.getString("key"))) {
                        fieldMetadata = field;
                        break;
                    }
                }
                WorkflowBranchConditionSupport.validateField(condition, fieldMetadata);
                return WorkflowBranchConditionSupport.matches(condition, data == null ? new JSONObject() : data, fieldMetadata);
            }
        }
        throw new ServiceException("申请冻结的流程分支不存在");
    }
}
