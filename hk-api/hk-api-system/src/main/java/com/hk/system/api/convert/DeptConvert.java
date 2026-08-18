package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.Dept;
import com.hk.system.api.domain.dto.DeptDTO;
import com.hk.system.api.domain.vo.DeptVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface DeptConvert extends BaseConvert<Dept, DeptDTO, DeptVO> {
}
