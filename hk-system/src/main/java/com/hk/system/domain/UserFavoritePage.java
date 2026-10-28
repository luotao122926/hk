package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户页面收藏实体。
 *
 * @author hk
 * @date 2026-08-24 00:00:00
 */
@Getter
@Setter
@TableName("sys_user_favorite_page")
public class UserFavoritePage extends BaseEntity {

    /**
     * 收藏标识。
     */
    @TableId(value = "favorite_id", type = IdType.AUTO)
    private Long favoriteId;

    /**
     * 用户标识。
     */
    private Long userId;

    /**
     * 用户账号快照。
     */
    private String userName;

    /**
     * 用户名称快照。
     */
    private String nickName;

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 系统编码快照。
     */
    private String systemCode;

    /**
     * 系统名称快照。
     */
    private String systemName;

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 菜单名称快照。
     */
    private String menuName;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 页面名称快照。
     */
    private String pageName;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

}
