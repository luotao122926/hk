package com.hk.common.core.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Jackson 3 自动配置装配验证测试。
 * <p>
 * 通过自动配置机制加载公共自动配置与 Boot Jackson 自动配置，验证两者在
 * Spring Boot 4 下正常共存：公共 ObjectMapper 为主转换器，Boot 创建的
 * Web JsonMapper 被公共日期格式模块定制，默认日期时间格式与 @JsonFormat
 * 注解优先语义均生效。
 *
 * @author hk
 * @date 2026-09-03 17:30:00
 */
@SpringJUnitConfig(JacksonAutoConfigurationTest.BootContextConfig.class)
class JacksonAutoConfigurationTest {

    /**
     * 仅加载公共 Jackson 自动配置的测试上下文配置。
     */
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(excludeName = {
            "com.hk.common.core.utils.SpringUtils",
            "com.hk.common.core.config.CommonCoreComponentConfiguration",
            "com.hk.common.core.excel.importer.config.ImportAutoConfiguration",
            "com.hk.common.core.threadpool.AlgorithmThreadPoolAutoConfiguration",
            "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
            "org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration",
            "org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration"
    })
    public static class BootContextConfig {
    }

    /**
     * 未标注格式注解的日期字段。
     */
    public static class PlainDateBean {

        /**
         * 日期字段。
         */
        public Date time;
    }

    /**
     * 标注格式注解的日期字段。
     */
    public static class AnnotatedDateBean {

        /**
         * 日期字段。
         */
        @JsonFormat(pattern = "yyyy/MM/dd")
        public Date time;
    }

    /**
     * 业务代码按 ObjectMapper 类型注入的公共对象转换器，应解析到 Boot 的 Web JsonMapper。
     */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Boot 自建的 Web JsonMapper。
     */
    @Autowired
    @Qualifier("jacksonJsonMapper")
    private JsonMapper webJsonMapper;

    /**
     * Spring 应用上下文。
     */
    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 验证仅存在 Boot 创建的单一 JsonMapper Bean，业务代码按 ObjectMapper 类型
     * 注入解析到同一实例。
     */
    @Test
    void beansCoexist() {
        assertThat(applicationContext.getBeanNamesForType(ObjectMapper.class))
                .containsExactly("jacksonJsonMapper");
        assertThat(objectMapper).isNotNull();
        assertThat(webJsonMapper).isNotNull();
        assertThat(objectMapper).isSameAs(webJsonMapper);
    }

    /**
     * 验证公共 ObjectMapper 支持默认日期时间格式解析与序列化。
     *
     * @throws Exception 转换失败时抛出
     */
    @Test
    void objectMapperAppliesDefaultDateFormat() throws Exception {
        PlainDateBean bean = objectMapper.readValue("{\"time\":\"2026-07-19 10:15:10\"}", PlainDateBean.class);
        assertThat(bean.time).isNotNull();
        assertThat(objectMapper.writeValueAsString(bean)).contains("2026-07-19 10:15:10");
    }

    /**
     * 验证 Boot 自建 Web JsonMapper 被公共日期模块定制，可解析默认日期时间格式。
     *
     * @throws Exception 转换失败时抛出
     */
    @Test
    void webJsonMapperAppliesDefaultDateFormat() throws Exception {
        PlainDateBean bean = webJsonMapper.readValue("{\"time\":\"2026-07-19 10:15:10\"}", PlainDateBean.class);
        assertThat(bean.time).isNotNull();
        assertThat(webJsonMapper.writeValueAsString(bean)).contains("2026-07-19 10:15:10");
    }

    /**
     * 验证 @JsonFormat 注解格式优先于模块默认格式。
     *
     * @throws Exception 转换失败时抛出
     */
    @Test
    void jsonFormatAnnotationTakesPrecedence() throws Exception {
        AnnotatedDateBean bean = webJsonMapper.readValue("{\"time\":\"2026/07/19\"}", AnnotatedDateBean.class);
        assertThat(bean.time).isNotNull();
        assertThat(webJsonMapper.writeValueAsString(bean)).contains("2026/07/19");
    }
}
