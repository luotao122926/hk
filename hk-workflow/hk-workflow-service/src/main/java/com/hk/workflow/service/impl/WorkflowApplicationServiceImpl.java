package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.workflow.domain.exception.DuplicateRequestIdException;
import com.hk.workflow.domain.exception.DuplicateSubmissionRoundException;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
import com.hk.workflow.domain.vo.WorkflowApplicationListItemVO;
import com.hk.workflow.mapper.WorkflowApplicationMapper;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 工作流申请持久化服务实现。
 *
 * @author hk
 * @date 2026-09-28 11:32:12
 */
@Service
public class WorkflowApplicationServiceImpl extends BatchServiceImpl<WorkflowApplicationMapper, WorkflowApplication>
        implements IWorkflowApplicationService {

    /**
     * 按条件查询当前申请人的工作流申请。
     *
     * @param query 申请查询条件，其中申请人标识不能为空
     * @return 工作流申请列表
     */
    @Override
    public List<WorkflowApplicationListItemVO> selectMyApplicationList(WorkflowApplicationDTO query) {
        if (query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            query.setBusinessType(query.getBusinessType().trim().toUpperCase(Locale.ROOT));
        }
        if (query.getBusinessId() != null && !query.getBusinessId().isBlank()) {
            query.setBusinessId(query.getBusinessId().trim());
        }
        return baseMapper.selectMyApplicationList(query);
    }

    /**
     * 按流程实例标识批量查询工作流申请。
     *
     * @param processInstanceIds 流程实例标识集合
     * @return 以流程实例标识为键的申请映射
     */
    @Override
    public Map<String, WorkflowApplication> selectByProcessInstanceIds(List<String> processInstanceIds) {
        if (processInstanceIds == null || processInstanceIds.isEmpty()) {
            return Map.of();
        }
        return list(new LambdaQueryWrapper<WorkflowApplication>()
                .in(WorkflowApplication::getProcessInstanceId, processInstanceIds))
                .stream().collect(Collectors.toMap(WorkflowApplication::getProcessInstanceId,
                        Function.identity(), (left, right) -> left));
    }

    /**
     * 保存新提交的工作流申请并识别唯一键冲突类型。
     *
     * @param application 待保存申请
     */
    @Override
    public void saveSubmission(WorkflowApplication application) {
        try {
            save(application);
        } catch (DuplicateKeyException exception) {
            if (getByRequestId(application.getRequestId()) != null) {
                throw new DuplicateRequestIdException(exception);
            }
            throw new DuplicateSubmissionRoundException(exception);
        }
    }

    /**
     * 绑定 Flowable 流程实例标识。
     *
     * @param application 工作流申请
     * @param processInstanceId 流程实例标识
     */
    @Override
    public void bindProcessInstance(WorkflowApplication application, String processInstanceId) {
        application.setProcessInstanceId(processInstanceId);
        if (!updateById(application)) {
            throw new ServiceException("工作流申请流程实例绑定失败");
        }
    }

    /**
     * 更新审批后的申请状态。
     *
     * @param application 工作流申请
     */
    @Override
    public void updateApprovalState(WorkflowApplication application) {
        if (!updateById(application)) {
            throw new ServiceException("工作流申请版本已变化，请刷新后重试");
        }
    }

    /**
     * 按申请标识锁定申请根记录。
     *
     * @param id 申请标识
     * @return 已锁定申请，不存在时返回空
     */
    @Override
    public WorkflowApplication getByIdForUpdate(Long id) {
        return baseMapper.selectByIdForUpdate(id);
    }

    /**
     * 锁定同一业务单据的最新申请轮次。
     *
     * @param businessType 业务类型
     * @param businessId   全局业务标识
     * @return 最新申请，不存在时返回空
     */
    @Override
    public WorkflowApplication getLatestForUpdate(String businessType, String businessId) {
        return baseMapper.selectLatestForUpdate(businessType, businessId);
    }

    /**
     * 按提交幂等标识查询申请。
     *
     * @param requestId 请求幂等标识
     * @return 已提交申请，不存在时返回空
     */
    @Override
    public WorkflowApplication getByRequestId(String requestId) {
        return baseMapper.selectByRequestId(requestId);
    }
}
