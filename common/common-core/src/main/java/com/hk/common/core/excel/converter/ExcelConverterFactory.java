package com.hk.common.core.excel.converter;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.exception.ServiceException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Excel转换器工厂。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public final class ExcelConverterFactory {

    /**
     * 转换器实例缓存。
     */
    private static final Map<Class<? extends ExcelConverter>, ExcelConverter> CACHE =
            new ConcurrentHashMap<>();

    /**
     * 私有构造方法。
     */
    private ExcelConverterFactory() {
    }

    /**
     * 根据Excel注解获取转换器。
     *
     * @param excel Excel注解
     * @return 转换器实例
     */
    public static ExcelConverter get(Excel excel) {
        try {
            return CACHE.computeIfAbsent(excel.converter(), type -> {
                try {
                    return type.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException ex) {
                    throw new ServiceException("Excel转换器创建失败: " + type.getName());
                }
            });
        } catch (RuntimeException ex) {
            if (ex instanceof ServiceException) {
                throw ex;
            }
            throw new ServiceException("Excel转换器加载失败: " + ex.getMessage());
        }
    }
}
