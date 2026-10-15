package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 系统页面和按钮关联表 sys_page_btn
 *
 * @author hk
 * @date 2026-10-15 16:50:00
 */
@Getter
@Setter
@TableName("sys_page_btn")
public class PageBtn implements Serializable {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 按钮标识。
     */
    private Long btnId;
}
