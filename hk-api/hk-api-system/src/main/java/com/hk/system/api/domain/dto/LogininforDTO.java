package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 登录日志数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class LogininforDTO extends BaseDTO {

    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 登录日志标识。
     */
    private Long infoId;

    /**
     * 用户名称。
     */
    private String userName;

    /**
     * 登录 IP 地址。
     */
    private String ipaddr;

    /**
     * 登录提示消息。
     */
    private String msg;

    /**
     * 访问时间。
     */
    private Date accessTime;

    /**
     * 访问时间范围开始值。
     */
    private Date accessTimeStart;

    /**
     * 访问时间范围结束值。
     */
    private Date accessTimeEnd;
}
