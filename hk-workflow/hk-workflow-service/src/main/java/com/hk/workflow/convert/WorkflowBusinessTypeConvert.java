package com.hk.workflow.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.workflow.domain.WorkflowBusinessType;
import com.hk.workflow.domain.dto.WorkflowBusinessTypeDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessTypeVO;
import org.mapstruct.Mapper;

/**
 * 工作流业务类型模型转换器。
 *
 * @author hk
 * @date 2026-09-23 10:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WorkflowBusinessTypeConvert
        extends BaseConvert<WorkflowBusinessType, WorkflowBusinessTypeDTO, WorkflowBusinessTypeVO> {
}
