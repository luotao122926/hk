package com.hk.system.permission.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.permission.domain.RoleDept;
import com.hk.system.permission.domain.dto.RoleDeptDTO;
import com.hk.system.permission.domain.vo.RoleDeptVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface RoleDeptConvert extends BaseConvert<RoleDept, RoleDeptDTO, RoleDeptVO> {
}
