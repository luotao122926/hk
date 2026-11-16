package com.hk.system.resource.domain.vo;

import com.hk.common.core.web.domain.LabelValue;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面列下拉选项视图对象。
 *
 * @author hk
 * @date 2026-08-21 00:00:00
 */
@Getter
@Setter
public class ColumnOptionVO extends LabelValue<Long> {

    /**
     * 所属页面标识。
     */
    private Long pageId;

    /**
     * 父列标识。
     */
    private Long parentId;

    /**
     * 列编码。
     */
    private String columnCode;

    /**
     * 列名称。
     */
    private String columnName;

    /**
     * 根据页面列信息创建下拉选项。
     *
     * @param label      选项名称
     * @param value      列标识
     * @param pageId     所属页面标识
     * @param parentId   父列标识
     * @param columnCode 列编码
     * @param columnName 列名称
     */
    public ColumnOptionVO(String label, Long value, Long pageId, Long parentId,
                          String columnCode, String columnName) {
        super(label, value);
        this.pageId = pageId;
        this.parentId = parentId;
        this.columnCode = columnCode;
        this.columnName = columnName;
    }
}
