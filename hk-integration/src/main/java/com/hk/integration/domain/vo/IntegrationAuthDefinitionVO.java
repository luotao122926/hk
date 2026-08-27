package com.hk.integration.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationParameterPosition;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 第三方接口鉴权定义视图对象。
 *
 * @author hk
 * @date 2026-08-27 09:38:13
 */
@Getter
@Setter
public class IntegrationAuthDefinitionVO extends BaseVO {

    /**
     * 序列化版本标识。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 鉴权配置标识。
     */
    private Long id;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 鉴权方向。
     */
    private IntegrationDirection direction;

    /**
     * 鉴权类型。
     */
    private IntegrationAuthType authType;

    /**
     * Token 参数名称。
     */
    private String tokenName;

    /**
     * Token 参数值。
     */
    private String tokenValue;

    /**
     * Token 前缀。
     */
    private String tokenPrefix;

    /**
     * Token 放置位置。
     */
    private IntegrationParameterPosition tokenPosition;

    /**
     * 第三方应用标识。
     */
    private String appKey;

    /**
     * 第三方应用密钥。
     */
    private String appSecret;

    /**
     * 主动访问获取 Token 的地址。
     */
    private String tokenUrl;

    /**
     * Token 过期时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    /**
     * 鉴权配置是否启用。
     */
    private boolean enabled;
}
