package com.hk.common.security.permission.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 登录快照中的字段条件，仅保留执行过滤所需的数据。
 *
 * @author hk
 * @date 2026-11-04 17:50:00
 */
@Getter
@Setter
public class DataPermissionConditionSnapshot implements Serializable {

    /**
     * 后端业务字段编码，由实际查询映射到可信 SQL 表达式。
     */
    private String fieldCode;

    /**
     * 条件运算符编码。
     */
    private String operator;

    /**
     * 过滤值的来源编码。
     */
    private String valueType;

    /**
     * 过滤值的数据类型编码。
     */
    private String dataType;

    /**
     * 过滤值集合。
     */
    private List<String> values = new ArrayList<>();

    /**
     * 设置过滤值，避免空集合引用。
     *
     * @param values 过滤值集合
     */
    public void setValues(List<String> values) {
        this.values = values == null ? new ArrayList<>() : values;
    }
}
