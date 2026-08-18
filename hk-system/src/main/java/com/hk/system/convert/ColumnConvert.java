package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.Column;
import com.hk.system.domain.dto.ColumnDTO;
import com.hk.system.domain.vo.ColumnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface ColumnConvert extends BaseConvert<Column, ColumnDTO, ColumnVO> {
}
