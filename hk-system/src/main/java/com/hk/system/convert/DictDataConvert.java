package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.DictData;
import com.hk.system.api.domain.dto.DictDataDTO;
import com.hk.system.api.domain.vo.DictDataVO;
import org.mapstruct.Mapper;

/**
 * 字典数据实体、数据传输对象和视图对象转换器。
 *
 * @author hk
 * @date 2026-08-25 16:10:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DictDataConvert extends BaseConvert<DictData, DictDataDTO, DictDataVO> {
}
