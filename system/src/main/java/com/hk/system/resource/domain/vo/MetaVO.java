package com.hk.system.resource.domain.vo;

import com.hk.common.core.utils.StringUtils;
import lombok.Getter;
import lombok.Setter;

/**
 * 路由展示元数据。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Getter
@Setter
public class MetaVO {

    /**
     * 页面标题。
     */
    private String title;

    /**
     * 菜单图标。
     */
    private String icon;

    /**
     * 是否禁用页面缓存。
     */
    private boolean noCache;

    /**
     * 外部链接地址。
     */
    private String link;

    public MetaVO() {
    }

    public MetaVO(String title, String icon) {
        this.title = title;
        this.icon = icon;
    }

    public MetaVO(String title, String icon, boolean noCache) {
        this.title = title;
        this.icon = icon;
        this.noCache = noCache;
    }

    public MetaVO(String title, String icon, String link) {
        this.title = title;
        this.icon = icon;
        this.link = link;
    }

    public MetaVO(String title, String icon, boolean noCache, String link) {
        this.title = title;
        this.icon = icon;
        this.noCache = noCache;
        if (StringUtils.ishttp(link)) {
            this.link = link;
        }
    }
}
