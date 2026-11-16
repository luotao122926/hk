package com.hk.system.api.resource.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统信息视图对象。
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
@Getter
@Setter
public class SystemVO extends BaseVO {

    /**
     * 系统标识。
     */
    private Long id;

    /**
     * 系统编码。
     */
    private String systemCode;

    /**
     * 系统显示名称。
     */
    private String systemName;

    /**
     * 系统类型，0表示系统管理，1表示业务平台。
     */
    private String systemType;

    /**
     * 系统图标标识。
     */
    private String icon;

    /**
     * 系统入口路由。
     */
    private String path;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 启用状态。
     */
    private String status;

    /**
     * 关联的菜单标识。
     */
    private Long[] menuIds;
}
