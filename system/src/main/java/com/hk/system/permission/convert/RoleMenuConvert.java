package com.hk.system.permission.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.permission.domain.RoleMenu;
import com.hk.system.permission.domain.dto.RoleMenuDTO;
import com.hk.system.permission.domain.vo.RoleMenuVO;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface RoleMenuConvert extends BaseConvert<RoleMenu, RoleMenuDTO, RoleMenuVO> {
}
