package com.hk.workflow.flowable;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.constant.WorkflowModelConstants;
import com.hk.workflow.constant.WorkflowRuntimeConstants;
import com.hk.workflow.core.support.WorkflowDataCodec;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.process.WorkflowBranchConditionSupport;
import com.hk.workflow.domain.process.WorkflowProcessModelSupport;
import com.hk.workflow.service.IWorkflowApplicationDataService;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Component;

/**
 * 从申请发布版本读取分支条件并进行受控计算。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component(WorkflowRuntimeConstants.CONDITION_RESOLVER_BEAN)
public class WorkflowBranchConditionResolver {

    private final IWorkflowApplicationService applicationService;
    private final IWorkflowProcessVersionService processVersionService;
    private final IWorkflowApplicationDataService dataService;

    /**
     * 创建运行时分支条件解析器。
     *
     * @param applicationService    申请持久化服务
     * @param processVersionService 流程版本服务
     * @param dataService           申请字段数据服务
     */
    public WorkflowBranchConditionResolver(IWorkflowApplicationService applicationService,
                                           IWorkflowProcessVersionService processVersionService,
                                           IWorkflowApplicationDataService dataService) {
        this.applicationService = applicationService;
        this.processVersionService = processVersionService;
        this.dataService = dataService;
    }

    /**
     * 计算指定连线是否符合申请表单数据。
     *
     * @param execution 流程执行上下文
     * @param source    连线起始节点
     * @param target    连线目标节点
     * @return 分支是否匹配
     * @throws ServiceException 申请或发布版本不存在时抛出
     */
    public boolean matches(DelegateExecution execution, String source, String target) {
        WorkflowApplication application = applicationService.getById(String.valueOf(execution.getVariable(WorkflowRuntimeConstants.APPLICATION_ID)));
        if (application == null) {
            throw new ServiceException("分支条件对应的工作流申请不存在");
        }
        WorkflowProcessVersion version = processVersionService.getById(application.getProcessVersionId());
        if (version == null) {
            throw new ServiceException("申请发布的流程版本不存在");
        }
        JSONObject model = WorkflowProcessModelSupport.parse(version.getModelJson());
        for (Object value : model.getJSONArray(WorkflowModelConstants.EDGES)) {
            JSONObject edge = value instanceof JSONObject object ? object : JSONObject.from(value);
            if (source.equals(edge.getString(WorkflowModelConstants.SOURCE)) && target.equals(edge.getString(WorkflowModelConstants.TARGET))) {
                JSONObject data = new JSONObject(WorkflowDataCodec.decode(dataService.readSnapshot(application.getId()), false));
                JSONObject condition = edge.getJSONObject(WorkflowModelConstants.CONDITION);
                JSONObject fieldMetadata = condition == null ? null
                        : findField(model.getJSONArray(WorkflowModelConstants.FIELDS), condition.getString(WorkflowModelConstants.FIELD), "");
                WorkflowBranchConditionSupport.validateField(condition, fieldMetadata);
                return WorkflowBranchConditionSupport.matches(condition, data, fieldMetadata);
            }
        }
        throw new ServiceException("申请发布的流程分支不存在");
    }

    /**
     * 按点分隔字段路径在流程字段契约中查找字段。
     *
     * @param fields    当前层字段
     * @param fieldPath 完整字段路径
     * @param prefix    父字段路径
     * @return 匹配字段，不存在时返回空
     */
    private JSONObject findField(JSONArray fields, String fieldPath, String prefix) {
        if (fields == null || fieldPath == null) {
            return null;
        }
        for (Object value : fields) {
            JSONObject field = value instanceof JSONObject object ? object : JSONObject.from(value);
            String path = prefix.isEmpty() ? field.getString(WorkflowModelConstants.KEY) : prefix + "." + field.getString(WorkflowModelConstants.KEY);
            if (fieldPath.equals(path)) {
                return field;
            }
            JSONObject nested = findField(field.getJSONArray(WorkflowModelConstants.CHILDREN), fieldPath, path);
            if (nested != null) {
                return nested;
            }
        }
        return null;
    }
}
