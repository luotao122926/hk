package com.hk.system.dictionary.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.api.dictionary.domain.dto.DictDataDTO;
import com.hk.system.api.dictionary.domain.vo.DictDataVO;
import com.hk.system.dictionary.domain.DictData;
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
