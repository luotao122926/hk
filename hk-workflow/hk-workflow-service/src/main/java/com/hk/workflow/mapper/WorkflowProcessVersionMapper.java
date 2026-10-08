package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;

import java.util.List;

/**
 * 工作流流程版本数据访问层。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public interface WorkflowProcessVersionMapper extends BatchMapper<WorkflowProcessVersion> {

    /**
     * 查询流程设计表中的版本数据及绑定的定义、表单信息。
     *
     * @param query 流程版本查询条件
     * @return 流程设计版本列表
     */
    List<WorkflowProcessVersionVO> selectProcessVersionList(WorkflowProcessVersionQueryDTO query);

    /**
     * 查询所有启用流程定义下的已发布流程版本。
     *
     * @return 已发布流程版本列表
     */
    List<WorkflowProcessVersionVO> selectPublishedList();
}
