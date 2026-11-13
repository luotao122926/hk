package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.ProductGroupSpecification;
import com.hk.basicdata.material.domain.dto.ProductGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ProductGroupSpecificationVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
