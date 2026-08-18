package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.ProductionLine;
import com.hk.item.domain.dto.ProductionLineDTO;
import com.hk.item.domain.vo.ProductionLineVO;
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
