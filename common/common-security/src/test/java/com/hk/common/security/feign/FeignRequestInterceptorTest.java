package com.hk.common.security.feign;

import com.hk.common.core.constant.RequestHeaderConstants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.core.trace.TraceContext;
import feign.RequestTemplate;
import feign.Target;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collection;
import java.util.List;

import static com.hk.common.core.constant.RequestHeaderConstants.SYSTEM_HEADER;
import static com.hk.common.core.constant.RequestHeaderConstants.TENANT_HEADER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Feign 请求上下文传播拦截器测试。
 *
 * @author hk
 * @date 2026-07-30 16:10:00
 */
class FeignRequestInterceptorTest {

    /**
     * 没有请求对象时仍能透传链路编号，并覆盖模板中的旧值。
     */
    @Test
    void forwardsTraceWithoutServletRequest() {
        String traceId = TraceContext.generate();
        RequestTemplate template = new RequestTemplate();
        template.header(RequestHeaderConstants.TRACE_ID_HEADER, "old");
        try (TraceContext.Scope ignored = TraceContext.open(traceId)) {
            new FeignRequestInterceptor().apply(template);
        }
        assertEquals(List.of(traceId), List.copyOf(template.headers().get(RequestHeaderConstants.TRACE_ID_HEADER)));
    }

    /**
     * 验证无 Servlet 上下文的异步 Feign 请求仍会携带内部来源标识。
     */
    @Test
    void shouldMarkFeignRequestAsInternalWithoutServletContext() {
        RequestTemplate requestTemplate = new RequestTemplate();

        new FeignRequestInterceptor().apply(requestTemplate);

        Collection<String> sourceHeaders = requestTemplate.headers().get(SecurityConstants.FROM_SOURCE);
        assertEquals(java.util.List.of(SecurityConstants.INNER), java.util.List.copyOf(sourceHeaders));
    }

    /**
     * 每次测试完成后清理当前线程的 Servlet 请求上下文。
     */
    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
        SecurityContextHolder.remove();
    }

    /**
     * 无 Servlet 请求时仍能从安全上下文传播完整页面身份。
     */
    @Test
    void shouldForwardPermissionScopeWithoutServletContext() {
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:200:300");
        RequestTemplate requestTemplate = new RequestTemplate();

        new FeignRequestInterceptor().apply(requestTemplate);

        assertEquals(List.of("100"), List.copyOf(requestTemplate.headers()
                .get(RequestHeaderConstants.PERMISSION_SYSTEM_HEADER)));
        assertEquals(List.of("200"), List.copyOf(requestTemplate.headers()
                .get(RequestHeaderConstants.PERMISSION_MENU_HEADER)));
        assertEquals(List.of("300"), List.copyOf(requestTemplate.headers()
                .get(RequestHeaderConstants.PERMISSION_PAGE_HEADER)));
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

    /**
     * 验证租户请求头会传递到下游业务服务。
     */
    @Test
    void shouldForwardTenantHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(TENANT_HEADER, "1001");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate requestTemplate = new RequestTemplate();

        new FeignRequestInterceptor().apply(requestTemplate);

        Collection<String> tenantHeaders = requestTemplate.headers().get(TENANT_HEADER);
        assertEquals(java.util.List.of("1001"), java.util.List.copyOf(tenantHeaders));
    }

    /**
     * 验证发往中心工作流服务的 Feign 请求不会携带租户头。
     */
    @Test
    void shouldSuppressTenantHeaderForWorkflowService() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(TENANT_HEADER, "1001");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate requestTemplate = new RequestTemplate();
        requestTemplate.header(TENANT_HEADER, "stale");
        requestTemplate.feignTarget(new Target.HardCodedTarget<>(Object.class, "workflow", "http://workflow"));

        new FeignRequestInterceptor().apply(requestTemplate);

        assertFalse(requestTemplate.headers().containsKey(TENANT_HEADER));
    }
}
