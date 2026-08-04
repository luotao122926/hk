package com.hk.integration.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.integration.auth.IntegrationAuthService;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.model.IntegrationAuthDefinition;
import com.hk.integration.model.request.IntegrationTokenRequest;
import com.hk.integration.service.IntegrationAuthDefinitionService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前服务 Token 鉴权控制器。
 *
 * @author hk
 * @date 2026-08-04 10:45:00
 */
@RestController
@RequestMapping("/integration/auth")
@ApiWhitelist
@ConditionalOnProperty(prefix = "hk.integration.controller", name = "enabled", havingValue = "true", matchIfMissing = true)
public class IntegrationAuthController {

    /**
     * 第三方接口鉴权配置服务。
     */
    private final IntegrationAuthDefinitionService authDefinitionService;

    /**
     * 第三方接口独立鉴权服务。
     */
    private final IntegrationAuthService authService;

    /**
     * 创建当前服务 Token 鉴权控制器。
     *
     * @param authDefinitionService 第三方接口鉴权配置服务
     * @param authService 第三方接口独立鉴权服务
     */
    public IntegrationAuthController(
            IntegrationAuthDefinitionService authDefinitionService,
            IntegrationAuthService authService) {
        this.authDefinitionService = authDefinitionService;
        this.authService = authService;
    }

    /**
     * 为第三方系统签发访问当前服务的 Token。
     *
     * @param channelCode 第三方系统编码
     * @param request Token 签发请求
     * @return Token 签发结果
     */
    @PostMapping("/{channelCode}/token")
    public AjaxResult generateToken(
            @PathVariable String channelCode,
            @RequestBody IntegrationTokenRequest request) {
        IntegrationAuthDefinition authDefinition = authDefinitionService
                .findByChannel(channelCode, IntegrationDirection.INBOUND)
                .orElseThrow(() -> new IllegalArgumentException("未配置当前服务 Token 鉴权：" + channelCode));
        return AjaxResult.success(authService.generateToken(authDefinition, request));
    }
}
