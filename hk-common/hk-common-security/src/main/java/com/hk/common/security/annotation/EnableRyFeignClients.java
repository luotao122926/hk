package com.hk.common.security.annotation;

import com.hk.common.security.feign.FeignAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

/**
 * 统一启用并配置项目 Feign 客户端扫描。
 *
 * @author hk
 * @date 2026-08-27 15:10:00
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@EnableFeignClients
public @interface EnableRyFeignClients {

    /**
     * Feign 客户端扫描包路径的快捷配置。
     *
     * @return Feign 客户端扫描包路径
     */
    String[] value() default {};

    /**
     * Feign 客户端扫描包路径。
     *
     * @return Feign 客户端扫描包路径
     */
    @AliasFor(annotation = EnableFeignClients.class, attribute = "basePackages")
    String[] basePackages() default {"com.hk"};

    /**
     * 用于定位 Feign 客户端扫描包的类型。
     *
     * @return 包定位类型集合
     */
    @AliasFor(annotation = EnableFeignClients.class, attribute = "basePackageClasses")
    Class<?>[] basePackageClasses() default {};

    /**
     * Feign 客户端默认配置类型。
     *
     * @return 默认配置类型集合
     */
    @AliasFor(annotation = EnableFeignClients.class, attribute = "defaultConfiguration")
    Class<?>[] defaultConfiguration() default {FeignAutoConfiguration.class};

    /**
     * 需要显式注册的 Feign 客户端类型。
     *
     * @return Feign 客户端类型集合
     */
    @AliasFor(annotation = EnableFeignClients.class, attribute = "clients")
    Class<?>[] clients() default {};
}
