package com.hk.common.core.excel.processor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 指定Excel业务策略使用的文件处理器。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface UseExcelProcessor {

    /**
     * 获取Excel处理器类型。
     *
     * @return Excel处理器类型
     */
    ExcelProcessorType value() default ExcelProcessorType.POI;
}
