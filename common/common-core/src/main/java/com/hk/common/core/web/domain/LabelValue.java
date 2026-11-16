package com.hk.common.core.web.domain;

import java.io.Serializable;

/**
 * 前端下拉选项统一数据模型。
 *
 * @param <T> 选项值类型
 * @author hk
 * @date 2026-08-20 00:00:00
 */
public class LabelValue<T> implements Serializable {

    /**
     * 选项显示文本。
     */
    private String label;

    /**
     * 选项业务值。
     */
    private T value;

    /**
     * 创建空选项。
     */
    public LabelValue() {
    }

    /**
     * 创建下拉选项。
     *
     * @param label 选项显示文本
     * @param value 选项业务值
     */
    public LabelValue(String label, T value) {
        this.label = label;
        this.value = value;
    }

    /**
     * 获取选项显示文本。
     *
     * @return 选项显示文本
     */
    public String getLabel() {
        return label;
    }

    /**
     * 设置选项显示文本。
     *
     * @param label 选项显示文本
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * 获取选项业务值。
     *
     * @return 选项业务值
     */
    public T getValue() {
        return value;
    }

    /**
     * 设置选项业务值。
     *
     * @param value 选项业务值
     */
    public void setValue(T value) {
        this.value = value;
    }
}
