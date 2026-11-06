package com.hk.system.resource.domain.vo;

import com.hk.system.resource.domain.Column;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面列响应视图对象。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
@Getter
@Setter
public class ColumnVO extends Column {

    /**
     * 所属页面。
     */
    private PageVO page;

    /**
     * 上级列定义。
     */
    private ColumnVO parent;
}
