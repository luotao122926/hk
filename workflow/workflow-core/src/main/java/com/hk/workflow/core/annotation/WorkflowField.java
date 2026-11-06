package com.hk.workflow.core.annotation;

import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.core.enums.WorkflowDisplayType;
import com.hk.workflow.core.enums.WorkflowSourceType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 声明工作流业务对象的字段元数据，子数据集递归使用相同注解。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface WorkflowField {
    /**
     * 稳定编码，空值使用属性名称。
     *
     * @return 稳定编码，空值使用属性名称
     */
    String key() default "";

    /**
     * 字段展示名称。
     *
     * @return 字段展示名称
     */
    String name();

    /**
     * 数据类型。
     *
     * @return 数据类型
     */
    WorkflowDataType type() default WorkflowDataType.AUTO;

    /**
     * 展示方式。
     *
     * @return 展示方式
     */
    WorkflowDisplayType display() default WorkflowDisplayType.TEXT;

    /**
     * 下拉来源。
     *
     * @return 下拉来源
     */
    WorkflowSourceType source() default WorkflowSourceType.NONE;

    /**
     * 实现 BaseCodeEnum 的枚举类。
     *
     * @return 实现 BaseCodeEnum 的枚举类
     */
    Class<?> enumClass() default Void.class;

    /**
     * 字典类型。
     *
     * @return 字典类型
     */
    String dictType() default "";

    /**
     * 已注册业务解析器编码。
     *
     * @return 已注册业务解析器编码
     */
    String resolver() default "";

    /**
     * 是否多选。
     *
     * @return 是否多选
     */
    boolean multiple() default false;

    /**
     * 是否必填。
     *
     * @return 是否必填
     */
    boolean required() default false;

    /**
     * 是否允许条件引用。
     *
     * @return 是否允许条件引用
     */
    boolean conditionEnabled() default false;

    /**
     * 展示格式。
     *
     * @return 展示格式
     */
    String format() default "";

    /**
     * 同级字段顺序。
     *
     * @return 同级字段顺序
     */
    int order() default 0;
}

