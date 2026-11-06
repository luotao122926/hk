package com.hk.system.dictionary.service;

import com.hk.system.api.dictionary.domain.dto.DictTypeDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.dictionary.domain.DictData;
import com.hk.system.dictionary.domain.DictType;

import java.util.List;
import java.util.Collection;

/**
 * 字典 业务层
 *
 * @author hk
 * @date 2026-09-29 16:23:47
 */
public interface IDictTypeService extends IService<DictType> {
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
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    List<DictData> selectDictDataByType(String dictType);

    /**
     * 根据字典类型重新构建完整字典缓存。
     *
     * @param dictType 字典类型编码
     */
    void refreshDictCache(String dictType);

    /**
     * 汇总查询多个字典及其数据项并刷新缓存，不逐个读取数据库。
     *
     * @param dictTypes 待刷新的字典类型
     */
    void refreshDictCaches(Collection<String> dictTypes);

    /**
     * 根据字典类型查询信息
     *
     * @param dictType 字典类型
     * @return 字典类型
     */
    DictType selectDictTypeByType(String dictType);

    /**
     * 批量删除字典信息
     *
     * @param dictIds 需要删除的字典ID
     */
    void deleteDictTypeByIds(Long[] dictIds);

    /**
     * 加载字典缓存数据
     */
    void loadingDictCache();

    /**
     * 清空字典缓存数据
     */
    void clearDictCache();

    /**
     * 重置字典缓存数据
     */
    void resetDictCache();

    /**
     * 仅根据字典类型校验唯一性，不排除当前记录。
     *
     * @param dictType 字典类型
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkDictTypeUnique(String dictType);
}
