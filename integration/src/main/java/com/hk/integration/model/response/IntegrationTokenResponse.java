package com.hk.integration.model.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Token 签发、第三方 Token 调用和 Token 解析的统一响应。
 *
 * @author hk
 * @date 2026-08-04 20:00:00
 */
@Data
public class IntegrationTokenResponse {

    /**
     * 访问 Token。
     */
    private String accessToken;

    /**
     * Token 类型前缀。
     */
    private String tokenPrefix;

    /**
     * Token 过期时间。
     */
    private LocalDateTime expireTime;

    /**
     * Token 所属第三方系统编码。
     */
    private String channelCode;

    /**
     * Token 所属客户端应用标识。
     */
    private String appKey;

    /**
     * Token 签发时间。
     */
    private LocalDateTime issuedTime;

}
