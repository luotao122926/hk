package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.OperLog;
import com.hk.system.api.domain.dto.OperLogDTO;
import com.hk.system.api.domain.vo.OperLogVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface OperLogConvert extends BaseConvert<OperLog, OperLogDTO, OperLogVO> {
}
