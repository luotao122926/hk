package com.hk.workflow.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.workflow.constant.WorkflowPersistenceConstants;
import com.hk.workflow.convert.WorkflowOperationLogConvert;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.model.WorkflowTaskResult;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowOperationLog;
import com.hk.workflow.domain.exception.DuplicateActionIdException;
import com.hk.workflow.domain.vo.WorkflowOperationLogVO;
import com.hk.workflow.mapper.WorkflowOperationLogMapper;
import com.hk.workflow.service.IWorkflowOperationLogService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 工作流操作日志持久化服务实现。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowOperationLogServiceImpl extends BaseServiceImpl<WorkflowOperationLogMapper, WorkflowOperationLog, WorkflowOperationLogVO>
        implements IWorkflowOperationLogService {

    private final WorkflowOperationLogConvert operationLogConvert;

    /**
     * 创建工作流操作日志持久化服务。
     *
     * @param operationLogConvert 操作日志模型转换器
     */
    public WorkflowOperationLogServiceImpl(WorkflowOperationLogConvert operationLogConvert) {
        this.operationLogConvert = operationLogConvert;
    }

    /**
     * 查询并恢复已经提交的审批动作结果。
     *
     * @param command 审批动作命令
     * @return 已提交结果，不存在时返回空
     */
    @Override
    public WorkflowTaskResult findCommittedResult(WorkflowTaskActionCommand command) {
        if (command == null || command.action() == null || command.applicationId() == null
                || command.applicationId().isBlank() || command.taskId() == null || command.taskId().isBlank()
                || command.actionId() == null || command.actionId().isBlank()
                || command.expectedVersion() == null) {
            throw new ServiceException("任务动作缺少必要参数");
        }
        WorkflowOperationLog existing = getOne(new LambdaQueryWrapper<WorkflowOperationLog>()
                .eq(WorkflowOperationLog::getApplicationId, Long.valueOf(command.applicationId()))
                .eq(WorkflowOperationLog::getActionId, command.actionId()));
        if (existing == null) {
            return null;
        }
        if (!command.taskId().equals(existing.getTaskId())
                || !command.action().name().equals(existing.getAction())) {
            throw new ServiceException("actionId 已被其他审批动作使用");
        }
        if (existing.getResultJson() == null || existing.getResultJson().isBlank()) {
            throw new ServiceException("审批动作结果尚未完成提交");
        }
        WorkflowTaskResult stored = JSON.parseObject(existing.getResultJson(), WorkflowTaskResult.class);
        return new WorkflowTaskResult(stored.applicationId(), stored.taskId(), stored.status(),
                stored.version(), true);
    }

    /**
     * 插入审批动作幂等屏障。
     *
     * @param application 工作流申请
     * @param command     审批动作命令
     * @param operator    当前操作人
     * @param nodeCode    当前节点编码
     * @return 待补充结果的操作日志
     */
    @Override
    public WorkflowOperationLog insertActionBarrier(WorkflowApplication application,
                                                    WorkflowTaskActionCommand command,
                                                    WorkflowOperator operator,
                                                    String nodeCode) {
        WorkflowOperationLog log = new WorkflowOperationLog();
        log.setId(IdWorker.getId());
        log.setApplicationId(application.getId());
        log.setActionId(command.actionId());
        log.setTaskId(command.taskId());
        log.setNodeCode(nodeCode);
        log.setAction(command.action().name());
        log.setComment(command.comment());
        log.setOperatorId(operator.userId());
        log.setOperatorName(operator.userName());
        log.setOccurredAt(new Date());
        try {
            save(log);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateActionIdException(exception);
        }
        return log;
    }

    /**
     * 写入审批动作最终结果。
     *
     * @param operationLog 操作日志
     * @param result       动作结果
     */
    @Override
    public void updateActionResult(WorkflowOperationLog operationLog, WorkflowTaskResult result) {
        operationLog.setResultJson(JSON.toJSONString(result));
        if (!updateById(operationLog)) {
            throw new ServiceException("审批动作结果写入失败");
        }
    }

    /**
     * 记录流程提交操作。
     *
     * @param application 工作流申请
     * @param request     提交请求
     */
    @Override
    public void appendSubmissionLog(WorkflowApplication application, WorkflowSubmitRequest request) {
        WorkflowOperationLog log = new WorkflowOperationLog();
        log.setId(IdWorker.getId());
        log.setApplicationId(application.getId());
        log.setActionId(request.requestId());
        log.setAction(WorkflowPersistenceConstants.SUBMIT_ACTION);
        log.setResultJson(JSON.toJSONString(Map.of(WorkflowPersistenceConstants.RESULT_STATUS,
                WorkflowApplicationStatus.APPROVING.name())));
        log.setOperatorId(request.applicantId());
        log.setOperatorName(request.applicantName());
        log.setOccurredAt(new Date());
        save(log);
    }

    /**
     * 按申请标识查询操作时间线。
     *
     * @param applicationId 申请标识
     * @return 按发生时间升序排列的操作日志
     */
    @Override
    public List<WorkflowOperationLogVO> selectTimeline(Long applicationId) {
        return list(new LambdaQueryWrapper<WorkflowOperationLog>()
                .eq(WorkflowOperationLog::getApplicationId, applicationId)
                .orderByAsc(WorkflowOperationLog::getOccurredAt))
                .stream().map(operationLogConvert::toVo).toList();
    }


}
