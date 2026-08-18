package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.File;
import com.hk.system.api.domain.dto.FileDTO;
import com.hk.system.api.domain.vo.FileVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface FileConvert extends BaseConvert<File, FileDTO, FileVO> {
}
