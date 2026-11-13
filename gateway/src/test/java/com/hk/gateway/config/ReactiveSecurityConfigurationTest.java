package com.hk.gateway.config;

import com.hk.common.redis.serializer.RedisTypeAliases;
import com.hk.common.security.auth.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ImportSelector;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.ClassUtils;

import java.util.Map;
import java.util.Arrays;
import java.util.Set;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 网关引入公共安全契约后仍保持 WebFlux 运行边界的回归测试。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
class ReactiveSecurityConfigurationTest {

    /**
     * 实际安全自动配置不能在响应式上下文注册 MVC、Servlet 令牌服务和异常处理器。
     */
    @Test
    void loadsSecurityContractsWithoutServletInfrastructure() {
        new ReactiveWebApplicationContextRunner().withUserConfiguration(SecurityImports.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean("com.hk.common.security.web.config.WebMvcConfig");
                    assertThat(context).doesNotHaveBean("com.hk.common.security.auth.service.TokenService");
                    assertThat(context).doesNotHaveBean("com.hk.common.security.web.handler.GlobalExceptionHandler");
                    Set<String> servletTypes = Set.of(
                            "com.hk.common.security.web.config.WebMvcConfig",
                            "com.hk.common.security.auth.service.TokenService",
                            "com.hk.common.security.web.handler.GlobalExceptionHandler");
                    assertThat(Arrays.stream(context.getBeanDefinitionNames())
                            .map(name -> context.getBeanFactory().getBeanDefinition(name).getBeanClassName())
                            .filter(Objects::nonNull)
                            .filter(servletTypes::contains).toList()).isEmpty();
                    assertThat(context).hasSingleBean(RedisTypeAliases.class);
                    assertThat(ClassUtils.isPresent("org.springframework.web.servlet.DispatcherServlet", getClass().getClassLoader())).isFalse();
                    String token = JwtUtils.createToken(Map.of("sample", "gateway"));
                    assertThat(JwtUtils.parseToken(token).get("sample")).isEqualTo("gateway");
                });
    }

    /**
     * 从安全模块的真实自动配置清单导入配置。
     *
     * @author hk
     * @date 2026-11-13 16:00:00
     */
    @Configuration(proxyBeanMethods = false)
    @Import(SecuritySelector.class)
    static class SecurityImports {
    }

    /**
     * 延迟到条件解析阶段加载可选的 Servlet 配置，避免测试直接加载 MVC 类型。
     *
     * @author hk
     * @date 2026-11-13 16:00:00
     */
    static class SecuritySelector implements ImportSelector {

        /**
         * 读取打包资源中的安全自动配置候选。
         *
         * @param metadata 导入配置的元数据
         * @return 安全自动配置类型名称
         */
        @Override
        public String[] selectImports(AnnotationMetadata metadata) {
            return ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader())
                    .getCandidates().stream().filter(name -> name.startsWith("com.hk.common.security."))
                    .toArray(String[]::new);
        }
    }
}
