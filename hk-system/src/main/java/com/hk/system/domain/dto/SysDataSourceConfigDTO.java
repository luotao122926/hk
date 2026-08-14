package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务数据源配置请求对象。
 *
 * @author hk
 * @date 2026-08-14 10:50:51
 */
@Getter
@Setter
public class SysDataSourceConfigDTO extends BaseDTO {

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
    @NotBlank(message = "数据源键不能为空")
    @Size(max = 64, message = "数据源键不能超过64个字符")
    private String dataSourceKey;

    /**
     * JDBC 连接地址。
     */
    @NotBlank(message = "JDBC连接地址不能为空")
    @Size(max = 500, message = "JDBC连接地址不能超过500个字符")
    private String url;

    /**
     * 数据库用户名。
     */
    @NotBlank(message = "数据库用户名不能为空")
    @Size(max = 100, message = "数据库用户名不能超过100个字符")
    private String username;

    /**
     * 数据库密码，修改时为空表示保留原密码。
     */
    @Size(max = 255, message = "数据库密码不能超过255个字符")
    private String password;

    /**
     * JDBC 驱动类名。
     */
    @NotBlank(message = "JDBC驱动类名不能为空")
    @Size(max = 255, message = "JDBC驱动类名不能超过255个字符")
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
    @Size(max = 1, message = "启用状态不能超过1个字符")
    private String status;

    /**
     * 备注信息。
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
