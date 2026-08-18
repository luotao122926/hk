package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.ItemSubstitute;
import com.hk.item.domain.dto.ItemSubstituteDTO;
import com.hk.item.domain.vo.ItemSubstituteVO;
import org.mapstruct.Mapper;

/**
 * 物料替代料关系模型转换器。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemSubstituteConvert extends BaseConvert<ItemSubstitute, ItemSubstituteDTO, ItemSubstituteVO> {
}
