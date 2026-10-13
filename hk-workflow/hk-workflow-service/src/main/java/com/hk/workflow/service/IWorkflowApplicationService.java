package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.exception.DuplicateRequestIdException;
import com.hk.workflow.domain.exception.DuplicateSubmissionRoundException;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
import com.hk.workflow.domain.vo.WorkflowApplicationDetailVO;
import com.hk.workflow.domain.vo.WorkflowApplicationListItemVO;

import java.util.List;
import java.util.Map;

/**
 * 工作流申请业务服务。
 *
 * @author hk
 * @date 2026-10-13 14:37:26
 */
public interface IWorkflowApplicationService extends IService<WorkflowApplication> {

    /**
     * 查询申请字段数据快照、当前任务和审批时间线，并校验当前用户查看资格。
     *
     * @param applicationId 申请标识
     * @param currentUserId 当前用户标识
     * @param administrator 是否为平台管理员
     * @param requestedTaskId 指定审批上下文的任务标识，为空时选择首个可办理任务
     * @return 申请聚合详情
     * @throws ServiceException 申请不存在、无权查看或节点动作配置无效时抛出
     */
    WorkflowApplicationDetailVO detail(Long applicationId, String currentUserId, boolean administrator,
                                      String requestedTaskId);

    /**
     * 按条件查询当前申请人的工作流申请。
     *
     * @param query 申请查询条件，其中申请人标识不能为空
     * @return 工作流申请列表
     */
    List<WorkflowApplicationListItemVO> selectMyApplicationList(WorkflowApplicationDTO query);

    /**
     * 按流程实例标识批量查询工作流申请。
     *
     * @param processInstanceIds 流程实例标识集合
     * @return 以流程实例标识为键的申请映射
     */
    Map<String, WorkflowApplication> selectByProcessInstanceIds(List<String> processInstanceIds);

    /**
     * 保存新提交的工作流申请并识别唯一键冲突类型。
     *
     * @param application 待保存申请
     * @throws DuplicateRequestIdException 请求幂等标识重复时抛出
     * @throws DuplicateSubmissionRoundException 提交轮次重复时抛出
     */
    void saveSubmission(WorkflowApplication application);

    /**
     * 绑定 Flowable 流程实例标识。
     *
     * @param application 工作流申请
     * @param processInstanceId 流程实例标识
     * @throws ServiceException 更新失败时抛出
     */
    void bindProcessInstance(WorkflowApplication application, String processInstanceId);

    /**
     * 更新审批后的申请状态。
     *
     * @param application 工作流申请
     * @throws ServiceException 乐观锁冲突时抛出
     */
    void updateApprovalState(WorkflowApplication application);

    /**
     * 按申请标识锁定申请根记录。
     *
     * @param id 申请标识
     * @return 已锁定申请，不存在时返回空
     */
    WorkflowApplication getByIdForUpdate(Long id);

    /**
     * 锁定同一业务单据的最新申请轮次。
     *
     * @param businessType 业务类型
     * @param businessId   全局业务标识
     * @return 最新申请，不存在时返回空
     */
    WorkflowApplication getLatestForUpdate(String businessType, String businessId);

    /**
     * 按提交幂等标识查询申请。
     *
     * @param requestId 请求幂等标识
     * @return 已提交申请，不存在时返回空
     */
    WorkflowApplication getByRequestId(String requestId);
}
