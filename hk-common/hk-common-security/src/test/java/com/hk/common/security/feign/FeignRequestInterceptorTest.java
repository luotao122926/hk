package com.hk.common.security.feign;

import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collection;

import static com.hk.common.core.constant.RequestHeaderConstants.SYSTEM_HEADER;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Feign 请求上下文传播拦截器测试。
 *
 * @author hk
 * @date 2026-07-30 16:10:00
 */
class FeignRequestInterceptorTest {

    /**
     * 每次测试完成后清理当前线程的 Servlet 请求上下文。
     */
    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    /**
     * 验证业务系统请求头会原样传递到下游 Feign 请求。
     */
    @Test
    void shouldForwardSystemHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(SYSTEM_HEADER, "IBP");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate requestTemplate = new RequestTemplate();

        new FeignRequestInterceptor().apply(requestTemplate);

        Collection<String> systemHeaders = requestTemplate.headers().get(SYSTEM_HEADER);
        assertEquals(java.util.List.of("IBP"), java.util.List.copyOf(systemHeaders));
    }

    /**
     * 验证客户端显式声明业务系统请求头时不会被入站上下文覆盖。
     */
    @Test
    void shouldKeepExplicitSystemHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(SYSTEM_HEADER, "IBP");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate requestTemplate = new RequestTemplate();
        requestTemplate.header(SYSTEM_HEADER, "SYSTEM");

        new FeignRequestInterceptor().apply(requestTemplate);

        Collection<String> systemHeaders = requestTemplate.headers().get(SYSTEM_HEADER);
        assertEquals(java.util.List.of("SYSTEM"), java.util.List.copyOf(systemHeaders));
    }
}
