package com.hk.basicdata.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.dto.OrganizationDTO;
import com.hk.basicdata.domain.vo.OrganizationVO;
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
