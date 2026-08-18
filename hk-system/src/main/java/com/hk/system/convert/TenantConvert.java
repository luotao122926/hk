package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.Tenant;
import com.hk.system.domain.dto.TenantDTO;
import com.hk.system.domain.vo.TenantVO;
import org.mapstruct.Mapper;

/**
 * 租户实体与请求数据对象转换器。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface TenantConvert extends BaseConvert<Tenant, TenantDTO, TenantVO> {
}
