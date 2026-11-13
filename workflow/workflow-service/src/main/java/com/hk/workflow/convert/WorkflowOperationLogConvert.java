package com.hk.workflow.convert;

import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.workflow.domain.WorkflowOperationLog;
import com.hk.workflow.domain.vo.WorkflowOperationLogVO;
import org.mapstruct.Mapper;

/**
 * 工作流操作日志模型转换器。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface WorkflowOperationLogConvert {

    /**
     * 将操作日志实体转换为时间线所需的响应对象。
     *
     * @param entity 操作日志实体
     * @return 操作日志响应对象
     */
    WorkflowOperationLogVO toVo(WorkflowOperationLog entity);
}
