package com.hk.common.snapshot.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 将标准快照实体及其已有服务绑定到源数据类型，不生成额外业务类。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SnapshotTable {

    /**
     * 获取当前服务内唯一的数据集编码。
     *
     * @return 数据集编码
     */
    String code();

    /**
     * 获取整体集合中元素的具体类型，来源主键必须为非空的 Long。
     *
     * @return 原始记录类型
     */
    Class<?> source();
}
