package com.hk.integration.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.integration.core.IntegrationInboundExecutor;
import com.hk.integration.model.response.IntegrationHandleResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 第三方对外接入统一控制器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
@RestController
@RequestMapping("/integration/inbound")
@ApiWhitelist
@ConditionalOnProperty(prefix = "hk.integration.controller", name = "enabled", havingValue = "true", matchIfMissing = true)
public class IntegrationInboundController {
    /**
     * 第三方对外接入执行器。
     */
    private final IntegrationInboundExecutor inboundExecutor;

    /**
     * 创建第三方对外接入统一控制器。
     *
     * @param inboundExecutor 第三方对外接入执行器
     */
    public IntegrationInboundController(IntegrationInboundExecutor inboundExecutor) {
        this.inboundExecutor = inboundExecutor;
    }

    /**
     * 接收第三方主动推送数据。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param body 请求报文
     * @param request HTTP 请求对象
     * @return 处理结果
     */
    @PostMapping("/{channelCode}/{apiCode}")
    public AjaxResult inbound(
            @PathVariable String channelCode,
            @PathVariable String apiCode,
            @RequestBody(required = false) String body,
            HttpServletRequest request) {
        IntegrationHandleResult result = inboundExecutor.execute(
                channelCode,
                apiCode,
                body,
                extractHeaders(request),
                extractQueries(request),
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr()
        );
        return AjaxResult.success(result);
    }

    /**
     * 提取请求头参数。
     *
     * @param request HTTP 请求对象
     * @return 请求头参数映射
     */
    private Map<String, String> extractHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        for (String name : Collections.list(names)) {
            headers.put(name, request.getHeader(name));
        }
        return headers;
    }

    /**
     * 提取查询参数。
     *
     * @param request HTTP 请求对象
     * @return 查询参数映射
     */
    private Map<String, String> extractQueries(HttpServletRequest request) {
        Map<String, String> queries = new HashMap<>();
        request.getParameterMap().forEach((name, values) -> {
            if (values != null && values.length > 0) {
                queries.put(name, values[0]);
            }
        });
        return queries;
    }
}
