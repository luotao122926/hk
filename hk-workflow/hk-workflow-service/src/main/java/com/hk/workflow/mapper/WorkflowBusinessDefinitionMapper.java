package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.dto.WorkflowBusinessDefinitionDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作流业务定义数据访问层。
 *
 * @author hk
 * @date 2026-10-08 10:26:17
 */
public interface WorkflowBusinessDefinitionMapper extends BatchMapper<WorkflowBusinessDefinition> {

    /**
     * 按条件查询业务类型展示列表。
     *
     * @param query 查询条件
     * @return 业务类型列表
     */
    List<WorkflowBusinessDefinitionVO> selectWorkflowBusinessDefinitionList(WorkflowBusinessDefinitionDTO query);

    /**
     * 查询业务类型展示详情。
     *
     * @param id 业务类型记录标识
     * @return 业务类型详情
     */
    WorkflowBusinessDefinitionVO selectWorkflowBusinessDefinitionById(Long id);

    /**
     * 按稳定业务类型编码查询实体。
     *
     * @param businessType 业务类型编码
     * @return 业务类型响应，不存在时返回空
     */
    WorkflowBusinessDefinitionVO selectByBusinessType(String businessType);

    /**
     * 查询稳定编码的重复记录数量。
     *
     * @param field 字段名白名单值
     * @param value 编码值
     * @param id    当前记录标识
     * @return 重复记录数
     */
    int countDuplicateCode(@Param("field") String field, @Param("value") String value, @Param("id") Long id);
}
