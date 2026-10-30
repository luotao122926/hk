package com.hk.system.domain;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 菜单和页面关联表 sys_menu_page。
 *
 * @author hk
 * @date 2026-08-21
 */
@Getter
@Setter
@TableName(value = "sys_menu_page", excludeProperty = {"id", "createBy", "createTime", "updateBy", "updateTime", "remark"})
public class MenuPage extends BaseEntity {

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 页面标识。
     */
    private Long pageId;
}
