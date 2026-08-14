package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务数据源配置响应对象。
 *
 * @author hk
 * @date 2026-08-14 10:50:51
 */
@Getter
@Setter
public class SysDataSourceConfigVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 配置标识。
     */
    private Long id;

    /**
     * 动态数据源键。
     */
    private String dataSourceKey;

    /**
     * JDBC 连接地址。
     */
    private String url;

    /**
     * 数据库用户名。
     */
    private String username;

    /**
     * JDBC 驱动类名。
     */
    private String driverClassName;

    /**
     * 最小空闲连接数。
     */
    private Integer minIdle;

    /**
     * 最大活动连接数。
     */
    private Integer maxActive;

    /**
     * 获取连接最大等待时间。
     */
    private Integer maxWait;

    /**
     * 启用状态，0表示正常，1表示停用。
     */
    private String status;
}
