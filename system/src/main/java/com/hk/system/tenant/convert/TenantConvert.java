package com.hk.system.tenant.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.tenant.domain.Tenant;
import com.hk.system.tenant.domain.dto.TenantDTO;
import com.hk.system.tenant.domain.vo.TenantVO;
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
