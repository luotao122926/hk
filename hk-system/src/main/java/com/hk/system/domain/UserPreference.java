package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户个性化配置实体。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Getter
@Setter
@TableName("sys_user_preference")
public class UserPreference extends BaseEntity {

    /**
     * 配置标识。
     */
    @TableId(value = "preference_id", type = IdType.AUTO)
    private Long preferenceId;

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
     * 配置键。
     */
    private String preferenceKey;

    /**
     * 配置值。
     */
    private String preferenceValue;

}
