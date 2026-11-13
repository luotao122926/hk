package com.hk.system.resource.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.resource.domain.Column;
import com.hk.system.resource.domain.dto.ColumnDTO;
import com.hk.system.resource.domain.vo.ColumnVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface ColumnConvert extends BaseConvert<Column, ColumnDTO, ColumnVO> {
}
