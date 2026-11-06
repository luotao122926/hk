package com.hk.common.core.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Properties 配置读取工具。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class PropertiesUtils {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(PropertiesUtils.class);

    /**
     * 禁止实例化工具类。
     */
    private PropertiesUtils() {
    }

    /**
     * 从线程上下文类加载器读取 UTF-8 Properties 资源。
     *
     * @param resourcePath 类路径资源地址
     * @return 配置集合；资源不存在或读取失败时返回空集合
     */
    public static Properties loadFromClasspath(String resourcePath) {
        Properties properties = new Properties();
        if (StringUtils.isBlank(resourcePath)) {
            return properties;
        }
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream input = classLoader.getResourceAsStream(resourcePath)) {
            if (input != null) {
                properties.load(new InputStreamReader(input, StandardCharsets.UTF_8));
            }
        } catch (Exception exception) {
            LOGGER.error("读取 Properties 资源失败，resourcePath={}", resourcePath, exception);
        }
        return properties;
    }
}
