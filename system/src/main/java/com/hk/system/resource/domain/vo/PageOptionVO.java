package com.hk.system.resource.domain.vo;

import com.hk.common.core.web.domain.LabelValue;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面下拉选项视图对象。
 *
 * @author hk
 * @date 2026-08-21 00:00:00
 */
@Getter
@Setter
public class PageOptionVO extends LabelValue<Long> {

    /**
     * 父页面标识。
     */
    private Long parentId;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 根据页面信息创建下拉选项。
     *
     * @param label    页面名称
     * @param value    页面标识
     * @param parentId 父页面标识
     * @param orderNum 显示顺序
     */
    public PageOptionVO(String label, Long value, Long parentId, Integer orderNum) {
        super(label, value);
        this.parentId = parentId;
        this.orderNum = orderNum;
    }
}
