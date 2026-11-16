package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.ItemGroupSpecification;
import com.hk.basicdata.material.domain.dto.ItemGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemGroupSpecificationVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 物料组规格模型转换器。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemGroupSpecificationConvert
        extends BaseConvert<ItemGroupSpecification, ItemGroupSpecificationDTO, ItemGroupSpecificationVO> {
}
