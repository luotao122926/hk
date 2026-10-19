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
 * @date 2026-10-08 11:01:10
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
     * 按标识查询并锁定业务定义，串行化同一业务类型的版本发布。
     *
     * @param id 业务类型记录标识
     * @return 被锁定的业务定义，不存在时返回空
     */
    WorkflowBusinessDefinition selectByIdForUpdate(Long id);

    /**
     * 查询稳定编码的重复记录数量。
     *
     * @param field 字段名白名单值
     * @param value 编码值
     * @param id    当前记录标识
     * @return 重复记录数
     */
    int countDuplicateCode(@Param("field") String field, @Param("value") String value, @Param("id") Long id);

    /**
     * 查询业务类型重复记录数量。
     *
     * @param businessType 业务类型编码
     * @param id           当前记录标识
     * @return 重复记录数
     */
    int countDuplicateBusinessType(@Param("businessType") String businessType, @Param("id") Long id);
}
