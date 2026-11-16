package com.hk.common.snapshot.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记整体数据中需要自动存储快照的集合字段，保存范围由后端定义。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SnapshotData {

    /**
     * 获取与目标快照实体一致的数据集编码。
     *
     * @return 数据集编码
     */
    String value();
}
