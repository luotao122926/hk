package com.hk.common.log.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.domain.dto.OperLogDTO;
import com.hk.common.log.domain.vo.OperLogVO;
import org.mapstruct.Mapper;

/**
 * 操作日志对象转换器。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface OperLogConvert extends BaseConvert<OperLog, OperLogDTO, OperLogVO> {
}
