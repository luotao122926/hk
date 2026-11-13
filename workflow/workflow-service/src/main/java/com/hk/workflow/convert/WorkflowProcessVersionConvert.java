package com.hk.workflow.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;
import org.mapstruct.Mapper;

/**
 * 工作流流程版本模型转换器。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WorkflowProcessVersionConvert
        extends BaseConvert<WorkflowProcessVersion, WorkflowProcessVersionDTO, WorkflowProcessVersionVO> {
}
