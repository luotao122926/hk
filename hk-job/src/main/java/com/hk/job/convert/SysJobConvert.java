package com.hk.job.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.job.domain.SysJob;
import com.hk.job.domain.dto.SysJobDTO;
import com.hk.job.domain.vo.SysJobVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysJobConvert extends BaseConvert<SysJob, SysJobDTO, SysJobVO> {
}
