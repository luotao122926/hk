package com.hk.workflow.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
import com.hk.workflow.domain.vo.WorkflowApplicationVO;
import org.mapstruct.Mapper;

/**
 * 工作流申请模型转换器。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WorkflowApplicationConvert
        extends BaseConvert<WorkflowApplication, WorkflowApplicationDTO, WorkflowApplicationVO> {
}
