package com.hk.workflow.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.dto.WorkflowBusinessDefinitionDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import org.mapstruct.Mapper;

/**
 * 工作流业务定义模型转换器。
 *
 * @author hk
 * @date 2026-10-08 10:26:17
 */
@Mapper(config = BaseMapperStruct.class)
public interface WorkflowBusinessDefinitionConvert
        extends BaseConvert<WorkflowBusinessDefinition, WorkflowBusinessDefinitionDTO, WorkflowBusinessDefinitionVO> {
}
