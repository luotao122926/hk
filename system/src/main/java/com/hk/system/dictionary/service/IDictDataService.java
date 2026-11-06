package com.hk.system.dictionary.service;

import com.hk.system.api.dictionary.domain.dto.DictDataDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.dictionary.domain.DictData;

import java.util.List;

/**
 * 字典 业务层
 *
 * @author hk
 */
public interface IDictDataService extends IService<DictData> {
    /**
     * 根据条件分页查询字典数据
     *
     * @param dictData 字典数据信息
     * @return 字典数据集合信息
     */
    List<DictData> selectDictDataList(DictDataDTO dictData);

    /**
     * 根据字典类型和字典键值查询字典数据信息
     *
     * @param dictType  字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    String selectDictLabel(String dictType, String dictValue);

    /**
     * 批量删除字典数据信息
     *
     * @param dictCodes 需要删除的字典数据ID
     */
    void deleteDictDataByIds(Long[] dictCodes);

}
