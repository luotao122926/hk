package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.ProductGroup;
import com.hk.item.domain.dto.ProductGroupDTO;
import com.hk.item.domain.vo.ProductGroupVO;
import org.mapstruct.Mapper;

/**
 * 产品组信息模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Mapper(config = BaseMapperStruct.class)
public interface ProductGroupConvert extends BaseConvert<ProductGroup, ProductGroupDTO, ProductGroupVO> {
}
