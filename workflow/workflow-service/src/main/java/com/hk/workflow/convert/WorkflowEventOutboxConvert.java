package com.hk.workflow.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.workflow.domain.WorkflowEventOutbox;
import com.hk.workflow.domain.dto.WorkflowEventOutboxDTO;
import com.hk.workflow.domain.vo.WorkflowEventOutboxVO;
import org.mapstruct.Mapper;

/**
 * 工作流事件发件箱模型转换器。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WorkflowEventOutboxConvert
        extends BaseConvert<WorkflowEventOutbox, WorkflowEventOutboxDTO, WorkflowEventOutboxVO> {
}
