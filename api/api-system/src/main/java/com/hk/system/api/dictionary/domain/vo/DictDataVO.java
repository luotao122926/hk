package com.hk.system.api.dictionary.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典数据视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class DictDataVO extends BaseVO {

    /**
     * 字典数据标识。
     */
    private Long id;

    /**
     * 字典排序。
     */
    private Long dictSort;

    /**
     * 字典标签。
     */
    private String dictLabel;

    /**
     * 字典键值。
     */
    private String dictValue;

    /**
     * 字典类型标识。
     */
    private Long dictTypeId;

    /**
     * 字典类型。
     */
    private String dictType;

    /**
     * 字典类型名称。
     */
    private String dictTypeName;

    /**
     * 样式属性。
     */
    private String cssClass;

    /**
     * 表格字典样式。
     */
    private String listClass;

    /**
     * 是否为默认值。
     */
    private String isDefault;

    /**
     * 字典状态。
     */
    private String status;

}

