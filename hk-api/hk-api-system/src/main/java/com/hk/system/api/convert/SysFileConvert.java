package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysFile;
import com.hk.system.api.domain.dto.SysFileDTO;
import com.hk.system.api.domain.vo.SysFileVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysFileConvert extends BaseConvert<SysFile, SysFileDTO, SysFileVO> {
}
