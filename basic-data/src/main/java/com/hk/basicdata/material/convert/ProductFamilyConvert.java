package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.ProductFamily;
import com.hk.basicdata.material.domain.dto.ProductFamilyDTO;
import com.hk.basicdata.material.domain.vo.ProductFamilyVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 产品组信息模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Mapper(config = BaseMapperStruct.class)
public interface ProductFamilyConvert extends BaseConvert<ProductFamily, ProductFamilyDTO, ProductFamilyVO> {
}
