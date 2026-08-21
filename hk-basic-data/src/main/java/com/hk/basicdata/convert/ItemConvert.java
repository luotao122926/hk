package com.hk.basicdata.convert;

import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.dto.ItemDTO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 物料主数据模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemConvert extends BaseConvert<Item, ItemDTO, ItemVO> {
}
