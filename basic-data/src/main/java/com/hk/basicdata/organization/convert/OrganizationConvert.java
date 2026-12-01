package com.hk.basicdata.organization.convert;

import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;
import com.hk.basicdata.organization.domain.dto.OrganizationDTO;
import com.hk.basicdata.organization.domain.vo.OrganizationVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;
import com.hk.basicdata.organization.domain.excel.OrganizationExcel;

/**
 * 组织信息模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface OrganizationConvert extends BaseConvert<Organization, OrganizationDTO, OrganizationVO> {

    /**
     * 将组织转换为跨服务公司快照。
     *
     * @param source 生产组织
     * @return 公司编码及名称快照
     */
    OrganizationApiVO toApiVo(Organization source);
    /**
     * 显式转换组织导入数据。
     *
     * @param source 导入行
     * @return 组织实体
     */
    Organization fromExcel(OrganizationExcel source);

    /**
     * 显式转换组织导出数据。
     *
     * @param source 组织实体
     * @return 导出行
     */
    OrganizationExcel toExcel(Organization source);
}
