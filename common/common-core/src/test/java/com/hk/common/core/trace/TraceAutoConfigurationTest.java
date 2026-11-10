package com.hk.common.core.trace;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证链路过滤器仅在 Servlet 容器中自动装配，避免影响非 Web 服务。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
class TraceAutoConfigurationTest {

    /**
     * Servlet 服务无需显式导入过滤器即可完成注册。
     */
    @Test
    void registersServletFilter() {
        new WebApplicationContextRunner().withUserConfiguration(TraceAutoConfiguration.class).run(context -> {
            assertThat(context).hasSingleBean(FilterRegistrationBean.class);
            FilterRegistrationBean<?> registration = context.getBean(FilterRegistrationBean.class);
            assertThat(registration.getFilter()).isInstanceOf(TraceIdFilter.class);
            assertThat(registration.isAsyncSupported()).isTrue();
        });
    }

    /**
     * 非 Web 场景不注册 Servlet 过滤器。
     */
    @Test
    void skipsNonWebApplications() {
        new ApplicationContextRunner().withUserConfiguration(TraceAutoConfiguration.class).run(context ->
                assertThat(context).doesNotHaveBean(FilterRegistrationBean.class));
    }
}
