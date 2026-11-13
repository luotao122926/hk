package com.hk.system.dictionary.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.api.dictionary.domain.dto.DictTypeDTO;
import com.hk.system.api.dictionary.domain.vo.DictCacheVO;
import com.hk.system.api.dictionary.domain.vo.DictTypeVO;
import com.hk.system.dictionary.domain.DictType;
import org.mapstruct.Mapper;

/**
 * 字典类型实体、数据传输对象和视图对象转换器。
 *
 * @author hk
 * @date 2026-08-25 16:10:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DictTypeConvert extends BaseConvert<DictType, DictTypeDTO, DictTypeVO> {

    /**
     * 将字典类型实体转换为字典缓存视图对象。
     *
     * @param entity 字典类型实体
     * @return 字典缓存视图对象
     */
    DictCacheVO toCacheVo(DictType entity);
}
