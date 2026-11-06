package com.hk.system.dictionary.mapper;

import com.hk.system.api.dictionary.domain.dto.DictTypeDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.dictionary.domain.DictType;

import java.util.List;

/**
 * 字典表 数据层
 *
 * @author hk
 */
public interface DictTypeMapper extends BatchMapper<DictType> {
    /**
     * 根据条件分页查询字典类型
     *
     * @param dictType 字典类型信息
     * @return 字典类型集合信息
     */
    List<DictType> selectDictTypeList(DictTypeDTO dictType);

    /**
     * 根据所有字典类型
     *
     * @return 字典类型集合信息
     */
    List<DictType> selectDictTypeAll();

    /**
     * 根据字典类型查询信息
     *
     * @param dictType 字典类型
     * @return 字典类型
     */
    DictType selectDictTypeByType(String dictType);

    /**
     * 校验字典类型称是否唯一
     *
     * @param dictType 字典类型
     * @return 结果
     */
    DictType checkDictTypeUnique(String dictType);
}
