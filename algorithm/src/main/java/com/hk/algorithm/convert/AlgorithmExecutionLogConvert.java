package com.hk.algorithm.convert;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.dto.AlgorithmExecutionLogDTO;
import com.hk.algorithm.domain.vo.AlgorithmExecutionLogVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 算法执行日志实体与查询数据对象转换器。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface AlgorithmExecutionLogConvert extends
        BaseConvert<AlgorithmExecutionLog, AlgorithmExecutionLogDTO, AlgorithmExecutionLogVO> {
}
