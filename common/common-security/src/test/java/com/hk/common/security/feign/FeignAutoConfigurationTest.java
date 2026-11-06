package com.hk.common.security.feign;

import org.junit.jupiter.api.Test;
import org.springframework.format.support.DefaultFormattingConversionService;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Feign 公共配置测试。
 *
 * @author hk
 * @date 2026-08-27 15:00:00
 */
class FeignAutoConfigurationTest {

    /**
     * 验证 Class 请求参数只输出全限定类名。
     */
    @Test
    void shouldFormatClassParameterAsQualifiedName() {
        DefaultFormattingConversionService conversionService =
                new DefaultFormattingConversionService();
        new FeignAutoConfiguration().classParameterFormatterRegistrar()
                .registerFormatters(conversionService);

        assertEquals("java.lang.String", conversionService.convert(String.class, String.class));
    }
}
