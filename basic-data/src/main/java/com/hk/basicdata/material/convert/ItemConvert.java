package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.vo.ItemVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
