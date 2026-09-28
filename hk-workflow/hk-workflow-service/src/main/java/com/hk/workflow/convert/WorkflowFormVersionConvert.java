package com.hk.workflow.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.dto.WorkflowFormVersionDTO;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;
import org.mapstruct.Mapper;

/**
 * 工作流表单版本模型转换器。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WorkflowFormVersionConvert
        extends BaseConvert<WorkflowFormVersion, WorkflowFormVersionDTO, WorkflowFormVersionVO> {
}
