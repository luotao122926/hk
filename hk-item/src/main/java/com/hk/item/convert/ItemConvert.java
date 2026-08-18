package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.Item;
import com.hk.item.domain.dto.ItemDTO;
import com.hk.item.domain.vo.ItemVO;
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
