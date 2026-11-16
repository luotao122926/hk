package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.dto.ItemFamilyDTO;
import com.hk.basicdata.material.domain.vo.ItemFamilyVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 物料组信息模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemFamilyConvert extends BaseConvert<ItemFamily, ItemFamilyDTO, ItemFamilyVO> {
}
