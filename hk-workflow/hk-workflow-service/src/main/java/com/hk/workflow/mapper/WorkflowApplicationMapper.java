package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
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
