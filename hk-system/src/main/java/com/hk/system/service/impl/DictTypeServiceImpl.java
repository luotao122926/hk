package com.hk.system.service.impl;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.api.domain.vo.DictTypeVO;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.DictUtils;
import com.hk.system.api.domain.vo.DictCacheVO;
import com.hk.system.convert.DictDataConvert;
import com.hk.system.convert.DictTypeConvert;
import com.hk.system.domain.DictData;
import com.hk.system.domain.DictType;
import com.hk.system.mapper.DictDataMapper;
import com.hk.system.mapper.DictTypeMapper;
import com.hk.system.service.IDictTypeService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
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
    public List<DictType> selectDictTypeList(DictType dictType) {
        return dictTypeMapper.selectDictTypeList(dictType);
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
        for (Long dictId : dictIds) {
            DictType dictType = getById(dictId);
            if (dictDataMapper.countDictDataByType(dictType.getDictType()) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", dictType.getDictName()));
            }
            removeById(dictId);
            DictUtils.removeDictCache(dictType.getDictType());
        }
    }

    /**
     * 加载字典缓存数据
     */
    @Override
    public void loadingDictCache() {
        DictData dictData = new DictData();
        dictData.setStatus("0");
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
        DictType oldDict = getById(dict.getDictId());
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
     * 校验字典类型名称是否唯一
     *
     * @param dict 字典类型
     * @return 结果
     */
    @Override
    public boolean checkDictTypeUnique(DictType dict) {
        Long dictId = StringUtils.isNull(dict.getDictId()) ? -1L : dict.getDictId();
        DictType dictType = dictTypeMapper.checkDictTypeUnique(dict.getDictType());
        if (StringUtils.isNotNull(dictType) && dictType.getDictId().longValue() != dictId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }
}

