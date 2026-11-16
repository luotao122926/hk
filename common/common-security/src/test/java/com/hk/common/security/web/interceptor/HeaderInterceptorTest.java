package com.hk.common.security.web.interceptor;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.exception.auth.NotLoginException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 请求头登录认证拦截器测试。
 *
 * @author hk
 * @date 2026-08-27 14:45:00
 */
class HeaderInterceptorTest {

    /**
     * 每次测试完成后清理当前线程的 Servlet 请求上下文。
     */
    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    /**
     * 验证带 Feign 内部来源标识的接口无需 Token 即可访问。
     *
     * @throws Exception 反射获取处理方法失败时抛出
     */
    @Test
    void shouldAllowFeignRequestWithoutToken() throws Exception {
        HeaderInterceptor interceptor = new HeaderInterceptor();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(SecurityConstants.FROM_SOURCE, SecurityConstants.INNER);
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod handlerMethod = new HandlerMethod(interceptor,
                HeaderInterceptor.class.getMethod("preHandle", HttpServletRequest.class,
                        HttpServletResponse.class, Object.class));

        assertTrue(interceptor.preHandle(request, response, handlerMethod));
    }

    /**
     * 验证仅使用 internal 路径且未携带 Feign 来源标识时仍需 Token。
     *
     * @throws Exception 反射获取处理方法失败时抛出
     */
    @Test
    void shouldNotWhitelistInternalPathWithoutFeignHeader() throws Exception {
        HeaderInterceptor interceptor = new HeaderInterceptor();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("/basic-data");
        request.setRequestURI("/basic-data/internal/common/query/dto");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod handlerMethod = new HandlerMethod(interceptor,
                HeaderInterceptor.class.getMethod("preHandle", HttpServletRequest.class,
                        HttpServletResponse.class, Object.class));

        assertThrows(NotLoginException.class,
                () -> interceptor.preHandle(request, response, handlerMethod));
    }
}
