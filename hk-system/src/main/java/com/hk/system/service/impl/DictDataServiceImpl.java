package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.api.domain.vo.DictDataVO;
import com.hk.system.domain.DictData;
import com.hk.system.mapper.DictDataMapper;
import com.hk.system.service.IDictDataService;
import com.hk.system.service.IDictTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 字典 业务层处理
 *
 * @author hk
 * @date 2026-09-29 16:23:47
 */
@Service
public class DictDataServiceImpl extends BaseServiceImpl<DictDataMapper, DictData, DictDataVO> implements IDictDataService {


    @Resource
    private DictDataMapper dictDataMapper;

    @Resource
    private IDictTypeService dictTypeService;

    /**
     * 根据条件分页查询字典数据
     *
     * @param dictData 字典数据信息
     * @return 字典数据集合信息
     */
    @Override
    public List<DictData> selectDictDataList(DictData dictData) {
        return dictDataMapper.selectDictDataList(dictData);
    }

    /**
     * 根据字典类型和字典键值查询字典数据信息
     *
     * @param dictType  字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    @Override
    public String selectDictLabel(String dictType, String dictValue) {
        return dictDataMapper.selectDictLabel(dictType, dictValue);
    }

    /**
     * 批量删除字典数据信息
     *
     * @param dictCodes 需要删除的字典数据ID
     */
    @Override
    public void deleteDictDataByIds(Long[] dictCodes) {
        Set<String> dictTypes = new HashSet<>();
        for (Long dictCode : dictCodes) {
            DictData data = getById(dictCode);
            removeById(dictCode);
            dictTypes.add(data.getDictType());
        }
        dictTypes.forEach(dictTypeService::refreshDictCache);
    }

    /**
     * 新增保存字典数据信息
     *
     * @param data 字典数据信息
     * @return 结果
     */
    @Override
    public boolean save(DictData data) {
        boolean result = super.save(data);
        if (result) {
            dictTypeService.refreshDictCache(data.getDictType());
        }
        return result;
    }

    /**
     * 修改保存字典数据信息
     *
     * @param data 字典数据信息
     * @return 结果
     */
    @Override
    public boolean updateById(DictData data) {
        DictData oldData = getById(data.getDictCode());
        boolean result = super.updateById(data);
        if (result) {
            if (oldData != null && !oldData.getDictType().equals(data.getDictType())) {
                dictTypeService.refreshDictCache(oldData.getDictType());
            }
            dictTypeService.refreshDictCache(data.getDictType());
        }
        return result;
    }


}

