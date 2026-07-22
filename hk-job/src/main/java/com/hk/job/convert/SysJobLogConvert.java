package com.hk.job.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.job.domain.SysJobLog;
import com.hk.job.domain.dto.SysJobLogDTO;
import com.hk.job.domain.vo.SysJobLogVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysJobLogConvert extends BaseConvert<SysJobLog, SysJobLogDTO, SysJobLogVO> {
}
