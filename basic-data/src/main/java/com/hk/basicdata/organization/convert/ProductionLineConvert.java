package com.hk.basicdata.organization.convert;

import com.hk.basicdata.organization.domain.ProductionLine;
import com.hk.basicdata.organization.domain.dto.ProductionLineDTO;
import com.hk.basicdata.organization.domain.vo.ProductionLineVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 产线信息模型转换器。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ProductionLineConvert extends BaseConvert<ProductionLine, ProductionLineDTO, ProductionLineVO> {
}
