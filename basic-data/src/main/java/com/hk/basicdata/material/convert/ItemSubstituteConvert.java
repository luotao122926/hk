package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.ItemSubstitute;
import com.hk.basicdata.material.domain.dto.ItemSubstituteDTO;
import com.hk.basicdata.material.domain.vo.ItemSubstituteVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
