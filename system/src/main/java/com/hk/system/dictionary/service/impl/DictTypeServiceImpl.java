package com.hk.system.dictionary.service.impl;

import com.hk.system.api.dictionary.domain.dto.DictDataDTO;
import com.hk.system.api.dictionary.domain.dto.DictTypeDTO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.system.api.dictionary.utils.DictUtils;
import com.hk.system.api.dictionary.domain.vo.DictCacheVO;
import com.hk.system.api.dictionary.domain.vo.DictTypeVO;
import com.hk.system.dictionary.convert.DictDataConvert;
import com.hk.system.dictionary.convert.DictTypeConvert;
import com.hk.system.dictionary.domain.DictData;
import com.hk.system.dictionary.domain.DictType;
import com.hk.system.dictionary.mapper.DictDataMapper;
import com.hk.system.dictionary.mapper.DictTypeMapper;
import com.hk.system.dictionary.service.IDictTypeService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 字典 业务层处理
 *
 * @author hk
 * @date 2026-09-29 16:23:47
 */
@Service
public class DictTypeServiceImpl extends BaseServiceImpl<DictTypeMapper, DictType, DictTypeVO> implements IDictTypeService {

    @Resource
    private DictTypeMapper dictTypeMapper;

    @Resource
    private DictDataMapper dictDataMapper;

    @Resource
    private DictTypeConvert dictTypeConvert;

    @Resource
    private DictDataConvert dictDataConvert;

    /**
     * 项目启动时，初始化字典到缓存
     */
    @PostConstruct
    public void init() {
        loadingDictCache();
    }

    /**
     * 根据条件分页查询字典类型
     *
     * @param dictType 字典类型信息
     * @return 字典类型集合信息
     */
    @Override
    public List<DictType> selectDictTypeList(DictTypeDTO dictType) {
        return queryWithDataPermission(dictType != null && dictType.isSkipDataPermission(), "selectDictTypeList",
                () -> dictTypeMapper.selectDictTypeList(dictType));
    }

    /**
     * 查询所有字典类型
     *
     * @return 字典类型集合信息
     */
    @Override
    public List<DictType> selectDictTypeAll() {
        return dictTypeMapper.selectDictTypeAll();
    }

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    @Override
    public List<DictData> selectDictDataByType(String dictType) {
        DictCacheVO dictionary = DictUtils.getDictCache(dictType);
        if (dictionary == null) {
            dictionary = buildDictCache(dictType);
        }
        return dictionary == null
                ? List.of()
                : dictDataConvert.toEntityListFromVoList(dictionary.getDictDataList());
    }

    /**
     * 根据字典类型重新构建完整字典缓存。
     *
     * @param dictType 字典类型编码
     */
    @Override
    public void refreshDictCache(String dictType) {
        if (buildDictCache(dictType) == null) {
            DictUtils.removeDictCache(dictType);
        }
    }

    /**
     * 汇总读取字典和启用的数据项，保留排序并移除已删除字典的缓存。
     *
     * @param dictTypes 待刷新的字典类型
     */
    @Override
    public void refreshDictCaches(Collection<String> dictTypes) {
        Map<String, DictType> types = BatchQueryUtils.query(dictTypes, batch -> dictTypeMapper.selectList(
                        Wrappers.<DictType>lambdaQuery().in(DictType::getDictType, batch)))
                .stream().collect(Collectors.toMap(DictType::getDictType, type -> type));
        Map<String, List<DictData>> data = BatchQueryUtils.query(types.keySet(), batch -> dictDataMapper.selectList(
                        Wrappers.<DictData>lambdaQuery().in(DictData::getDictType, batch)
                                .eq(DictData::getStatus, CommonStatus.ENABLED.getCode()).orderByAsc(DictData::getDictSort)))
                .stream().collect(Collectors.groupingBy(DictData::getDictType));
        for (String code : dictTypes) {
            DictType type = types.get(code);
            if (type == null) {
                DictUtils.removeDictCache(code);
            } else {
                DictUtils.setDictCache(createDictCache(type, data.getOrDefault(code, List.of())));
            }
        }
    }

    /**
     * 根据字典类型查询信息
     *
     * @param dictType 字典类型
     * @return 字典类型
     */
    @Override
    public DictType selectDictTypeByType(String dictType) {
        return dictTypeMapper.selectDictTypeByType(dictType);
    }

    /**
     * 批量删除字典类型信息
     *
     * @param dictIds 需要删除的字典ID
     */
    @Override
    public void deleteDictTypeByIds(Long[] dictIds) {
        List<DictType> dictionaries = BatchQueryUtils.query(Arrays.asList(dictIds), batch ->
                dictTypeMapper.selectList(Wrappers.<DictType>lambdaQuery().in(DictType::getId, batch)));
        List<String> types = dictionaries.stream().map(DictType::getDictType).toList();
        Set<String> usedTypes = BatchQueryUtils.query(types, batch -> dictDataMapper.selectList(
                        Wrappers.<DictData>lambdaQuery().select(DictData::getDictType)
                                .in(DictData::getDictType, batch).groupBy(DictData::getDictType)))
                .stream().map(DictData::getDictType).collect(Collectors.toSet());
        for (DictType dictType : dictionaries) {
            if (usedTypes.contains(dictType.getDictType())) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", dictType.getDictName()));
            }
        }
        if (removeBatchByIds(Arrays.asList(dictIds))) {
            dictionaries.forEach(dictType -> DictUtils.removeDictCache(dictType.getDictType()));
        }
    }

    /**
     * 加载字典缓存数据
     */
    @Override
    public void loadingDictCache() {
        DictDataDTO dictData = new DictDataDTO();
        dictData.setStatus(CommonStatus.ENABLED.getCode());
        Map<String, List<DictData>> dictDataMap = dictDataMapper.selectDictDataList(dictData).stream().collect(Collectors.groupingBy(DictData::getDictType));
        for (DictType dictType : dictTypeMapper.selectDictTypeAll()) {
            List<DictData> dictDatas = dictDataMap.getOrDefault(dictType.getDictType(), List.of()).stream()
                    .sorted(Comparator.comparing(DictData::getDictSort))
                    .collect(Collectors.toList());
            DictUtils.setDictCache(createDictCache(dictType, dictDatas));
        }
    }

    /**
     * 清空字典缓存数据
     */
    @Override
    public void clearDictCache() {
        DictUtils.clearDictCache();
    }

    /**
     * 重置字典缓存数据
     */
    @Override
    public void resetDictCache() {
        clearDictCache();
        loadingDictCache();
    }

    /**
     * 新增保存字典类型信息
     *
     * @param dict 字典类型信息
     * @return 结果
     */
    @Override
    public boolean save(DictType dict) {
        boolean result = super.save(dict);
        if (result) {
            refreshDictCache(dict.getDictType());
        }
        return result;
    }

    /**
     * 修改保存字典类型信息
     *
     * @param dict 字典类型信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(DictType dict) {
        DictType oldDict = getById(dict.getId());
        dictDataMapper.updateDictDataType(oldDict.getDictType(), dict.getDictType());
        boolean result = super.updateById(dict);
        if (result) {
            if (!oldDict.getDictType().equals(dict.getDictType())) {
                DictUtils.removeDictCache(oldDict.getDictType());
            }
            refreshDictCache(dict.getDictType());
        }
        return result;
    }

    /**
     * 从数据库读取字典管理数据及数据项并写入缓存。
     *
     * @param dictType 字典类型编码
     * @return 字典缓存视图对象，字典不存在时返回空
     */
    private DictCacheVO buildDictCache(String dictType) {
        DictType type = dictTypeMapper.selectDictTypeByType(dictType);
        if (type == null) {
            return null;
        }
        List<DictData> dictDatas = dictDataMapper.selectDictDataByType(dictType);
        DictCacheVO dictionary = createDictCache(type, dictDatas);
        DictUtils.setDictCache(dictionary);
        return dictionary;
    }

    /**
     * 将字典实体及数据项转换为完整字典缓存视图对象。
     *
     * @param dictType  字典类型实体
     * @param dictDatas 字典数据项集合
     * @return 字典缓存视图对象
     */
    private DictCacheVO createDictCache(DictType dictType, List<DictData> dictDatas) {
        DictCacheVO dictionary = dictTypeConvert.toCacheVo(dictType);
        dictionary.setDictDataList(dictDataConvert.toVoList(
                dictDatas == null ? List.of() : dictDatas));
        return dictionary;
    }

    /**
     * 仅根据字典类型校验唯一性，不排除当前记录。
     *
     * @param dictType 字典类型
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkDictTypeUnique(String dictType) {
        return dictTypeMapper.checkDictTypeUnique(dictType) == null;
    }
}

