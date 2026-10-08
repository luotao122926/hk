package com.hk.system.api.domain.vo;

import lombok.Getter;

import java.util.Collections;
import java.util.List;

/**
 * 字典缓存视图对象，包含完整字典管理信息及其数据项集合。
 *
 * @author hk
 * @date 2026-09-29 16:23:47
 */
@Getter
public class DictCacheVO extends DictTypeVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 字典数据项集合。
     */
    private List<DictDataVO> dictDataList = Collections.emptyList();

    /**
     * 设置字典数据项集合，空值统一转换为空集合。
     *
     * @param dictDataList 字典数据项集合
     */
    public void setDictDataList(List<DictDataVO> dictDataList) {
        this.dictDataList = dictDataList == null ? Collections.emptyList() : dictDataList;
    }
}
