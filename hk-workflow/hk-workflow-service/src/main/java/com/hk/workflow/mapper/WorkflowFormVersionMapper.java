package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.dto.WorkflowFormVersionQueryDTO;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;

import java.util.List;

/**
 * 工作流表单版本数据访问层。
 *
 * @author hk
 * @date 2026-09-23 10:30:00
 */
public interface WorkflowFormVersionMapper extends BatchMapper<WorkflowFormVersion> {

    /**
     * 分页查询表单版本及其流程定义核心字段。
     *
     * @param query 表单版本查询条件
     * @return 表单版本列表
     */
    List<WorkflowFormVersionVO> selectFormVersionList(WorkflowFormVersionQueryDTO query);
}
