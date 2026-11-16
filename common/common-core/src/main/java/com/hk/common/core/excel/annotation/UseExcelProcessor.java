package com.hk.common.core.excel.annotation;

import com.hk.common.core.excel.processor.ExcelProcessorType;

import java.lang.annotation.*;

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
