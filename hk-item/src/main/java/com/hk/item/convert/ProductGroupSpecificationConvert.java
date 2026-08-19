package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.ProductGroupSpecification;
import com.hk.item.domain.dto.ProductGroupSpecificationDTO;
import com.hk.item.domain.vo.ProductGroupSpecificationVO;
import org.mapstruct.Mapper;

/**
 * 产品组规格模型转换器。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ProductGroupSpecificationConvert
        extends BaseConvert<ProductGroupSpecification, ProductGroupSpecificationDTO, ProductGroupSpecificationVO> {
}
