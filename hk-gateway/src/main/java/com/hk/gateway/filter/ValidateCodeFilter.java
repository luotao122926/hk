package com.hk.gateway.filter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.utils.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.gateway.config.properties.CaptchaProperties;
import com.hk.gateway.service.ValidateCodeService;
import jakarta.annotation.Resource;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;

/**
 * 验证码过滤器
 *
 * @author hk
 */
@Component
public class ValidateCodeFilter extends AbstractGatewayFilterFactory<Object> {
    private final static String[] VALIDATE_URL = new String[]{"/hk-auth/login", "/hk-auth/register"};
    private static final String CODE = "code";
    private static final String UUID = "uuid";

    @Resource
    private ValidateCodeService validateCodeService;

    @Resource
    private CaptchaProperties captchaProperties;

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            String requestPath = exchange.getRequest().getURI().getPath();

            if (!StringUtils.equalsAnyIgnoreCase(requestPath, VALIDATE_URL)
                    || !Boolean.TRUE.equals(captchaProperties.getEnabled())) {
                return chain.filter(exchange);
            }

            String requestBody = exchange.getAttribute(ServerWebExchangeUtils.CACHED_REQUEST_BODY_ATTR);
            if (StringUtils.isEmpty(requestBody)) {
                return ServletUtils.webFluxResponseWriter(exchange.getResponse(), "验证码请求参数不能为空");
            }

            try {
                JSONObject obj = JSON.parseObject(requestBody);
                if (obj == null) {
                    return ServletUtils.webFluxResponseWriter(exchange.getResponse(), "验证码请求参数不能为空");
                }
                validateCodeService.checkCaptcha(obj.getString(CODE), obj.getString(UUID));
            } catch (Exception e) {
                return ServletUtils.webFluxResponseWriter(exchange.getResponse(), e.getMessage());
            }
            return chain.filter(exchange);
        };
    }
}

