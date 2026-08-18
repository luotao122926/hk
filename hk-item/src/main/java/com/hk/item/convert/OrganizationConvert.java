package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.Organization;
import com.hk.item.domain.dto.OrganizationDTO;
import com.hk.item.domain.vo.OrganizationVO;
import org.mapstruct.Mapper;

/**
 * 组织信息模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface OrganizationConvert extends BaseConvert<Organization, OrganizationDTO, OrganizationVO> {
}
