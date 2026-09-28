package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.workflow.domain.WorkflowBusinessType;
import com.hk.workflow.domain.dto.WorkflowBusinessTypeDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessTypeVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作流业务类型数据访问层。
 *
 * @author hk
 * @date 2026-09-23 10:30:00
 */
public interface WorkflowBusinessTypeMapper extends BatchMapper<WorkflowBusinessType> {

    /**
     * 按条件查询业务类型展示列表。
     *
     * @param query 查询条件
     * @return 业务类型列表
     */
    List<WorkflowBusinessTypeVO> selectWorkflowBusinessTypeList(WorkflowBusinessTypeDTO query);

    /**
     * 查询业务类型展示详情。
     *
     * @param id 业务类型记录标识
     * @return 业务类型详情
     */
    WorkflowBusinessTypeVO selectWorkflowBusinessTypeById(Long id);

    /**
     * 按稳定业务类型编码查询实体。
     *
     * @param businessType 业务类型编码
     * @return 业务类型响应，不存在时返回空
     */
    WorkflowBusinessTypeVO selectByBusinessType(String businessType);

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
