package com.hk.basicdata.organization.convert;

import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.domain.dto.OrganizationDTO;
import com.hk.basicdata.organization.domain.vo.OrganizationVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
