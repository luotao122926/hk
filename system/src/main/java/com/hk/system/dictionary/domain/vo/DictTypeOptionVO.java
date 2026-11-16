package com.hk.system.dictionary.domain.vo;

import com.hk.common.core.web.domain.LabelValue;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典类型下拉选项视图对象。
 *
 * @author hk
 * @date 2026-08-21 00:00:00
 */
@Getter
@Setter
public class DictTypeOptionVO extends LabelValue<Long> {

    /**
     * 字典名称。
     */
    private String dictName;

    /**
     * 字典类型编码。
     */
    private String dictType;

    /**
     * 根据字典类型创建下拉选项。
     *
     * @param label    选项名称
     * @param value    字典标识
     * @param dictName 字典名称
     * @param dictType 字典类型编码
     */
    public DictTypeOptionVO(String label, Long value, String dictName, String dictType) {
        super(label, value);
        this.dictName = dictName;
        this.dictType = dictType;
    }
}
