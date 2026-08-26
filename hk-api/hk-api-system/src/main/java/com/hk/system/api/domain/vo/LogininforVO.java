package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 登录日志视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class LogininforVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    /**
     * 登录日志标识。
     */
    private Long infoId;

    /**
     * 用户账号。
     */
    private String userName;

    /**
     * 登录状态。
     */
    private String status;

    /**
     * 登录 IP 地址。
     */
    private String ipaddr;

    /**
     * 登录消息。
     */
    private String msg;

    /**
     * 访问时间。
     */
    private Date accessTime;
}
