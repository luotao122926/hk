package com.hk.system.user.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 当前在线会话数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class UserOnlineDTO extends BaseQueryDTO {

    /**
     * 会话编号。
     */
    private String tokenId;

    /**
     * 用户名称。
     */
    private String userName;

    /**
     * 登录 IP 地址。
     */
    private String ipaddr;

    /**
     * 登录地址。
     */
    private String loginLocation;

    /**
     * 浏览器类型。
     */
    private String browser;

    /**
     * 操作系统。
     */
    private String os;

    /**
     * 登录时间戳，单位为毫秒。
     */
    private Long loginTime;
}
