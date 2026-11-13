package com.hk.system.permission.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.api.permission.domain.dto.RoleDTO;
import com.hk.system.api.permission.domain.vo.RoleVO;
import com.hk.system.permission.domain.Role;
import org.mapstruct.Mapper;

/**
 * 角色实体、数据传输对象和视图对象转换器。
 *
 * @author hk
 * @date 2026-08-25 16:10:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface RoleConvert extends BaseConvert<Role, RoleDTO, RoleVO> {
}
