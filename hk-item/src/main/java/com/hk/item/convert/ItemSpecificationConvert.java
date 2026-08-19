package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.ItemSpecification;
import com.hk.item.domain.dto.ItemSpecificationDTO;
import com.hk.item.domain.vo.ItemSpecificationVO;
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
