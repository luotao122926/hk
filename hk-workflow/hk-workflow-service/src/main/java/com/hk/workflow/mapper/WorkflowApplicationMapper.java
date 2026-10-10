package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
import com.hk.workflow.domain.dto.WorkflowTaskQueryDTO;
import com.hk.workflow.domain.vo.WorkflowTaskListItemVO;
import com.hk.workflow.domain.vo.WorkflowApplicationListItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作流申请数据访问层。
 *
 * @author hk
 * @date 2026-09-28 11:32:12
 */
public interface WorkflowApplicationMapper extends BatchMapper<WorkflowApplication> {

    /**
     * 按条件查询当前申请人的工作流申请。
     *
     * @param query 申请查询条件
     * @return 工作流申请列表
     */
    List<WorkflowApplicationListItemVO> selectMyApplicationList(WorkflowApplicationDTO query);

    /**
     * 查询当前用户已关联申请的活动待办任务。
     *
     * @param query 任务查询条件与服务端用户范围
     * @return 待办任务列表，由公共分页上下文分页
     */
    List<WorkflowTaskListItemVO> selectTodoTaskList(WorkflowTaskQueryDTO query);

    /**
     * 根据已提交的办理日志查询当前用户实际处理过的任务。
     *
     * @param query 任务查询条件与服务端用户范围
     * @return 已办任务列表，同一用户对同一任务仅保留最后一次办理记录
     */
    List<WorkflowTaskListItemVO> selectDoneTaskList(WorkflowTaskQueryDTO query);

    /**
     * 按申请标识锁定申请根记录。
     *
     * @param id 申请标识
     * @return 已锁定申请，不存在时返回空
     */
    WorkflowApplication selectByIdForUpdate(@Param("id") Long id);

    /**
     * 锁定同一业务单据的最新申请轮次。
     *
     * @param businessType 业务类型
     * @param businessId   全局业务标识
     * @return 最新申请
     */
    WorkflowApplication selectLatestForUpdate(@Param("businessType") String businessType,
                                              @Param("businessId") String businessId);

    /**
     * 按提交幂等标识查询申请。
     *
     * @param requestId 请求幂等标识
     * @return 已提交申请
     */
    WorkflowApplication selectByRequestId(String requestId);
}
