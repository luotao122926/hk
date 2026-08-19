package com.hk.basicdata.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.basicdata.domain.ItemSpecification;
import com.hk.basicdata.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.domain.vo.ItemSpecificationVO;
import org.mapstruct.Mapper;

/**
 * 物料规格模型转换器。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemSpecificationConvert extends BaseConvert<ItemSpecification, ItemSpecificationDTO, ItemSpecificationVO> {
}
