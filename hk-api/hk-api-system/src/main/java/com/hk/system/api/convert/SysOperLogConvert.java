package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysOperLog;
import com.hk.system.api.domain.dto.SysOperLogDTO;
import com.hk.system.api.domain.vo.SysOperLogVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysOperLogConvert extends BaseConvert<SysOperLog, SysOperLogDTO, SysOperLogVO> {
}
