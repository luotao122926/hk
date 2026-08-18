package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysTenant;
import com.hk.system.domain.dto.SysTenantDTO;
import com.hk.system.domain.vo.SysTenantVO;
import org.mapstruct.Mapper;

/**
 * 租户实体与请求数据对象转换器。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface SysTenantConvert extends BaseConvert<SysTenant, SysTenantDTO, SysTenantVO> {
}
