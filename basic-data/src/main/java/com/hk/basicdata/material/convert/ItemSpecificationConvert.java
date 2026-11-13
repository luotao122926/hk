package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.ItemSpecification;
import com.hk.basicdata.material.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemSpecificationVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
