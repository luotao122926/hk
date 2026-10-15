package com.hk.common.core.model;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 登录态中的字段值数据权限条件快照。
 *
 * @author hk
 * @date 2026-10-14 12:00:00
 */
public class DataPermissionConditionSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 页面列标识。
     */
    private Long columnId;

    /**
     * 后端业务字段编码。
     */
    private String fieldCode;

    /**
     * 运算符。
     */
    private String operator;

    /**
     * 值类型。
     */
    private String valueType;

    /**
     * 条件值数据类型。
     */
    private String dataType;

    /**
     * 条件值集合。
     */
    private List<String> values = new ArrayList<>();

    /**
     * 获取页面标识。
     *
     * @return 页面标识
     */
    public Long getPageId() {
        return pageId;
    }

    /**
     * 设置页面标识。
     *
     * @param pageId 页面标识
     */
    public void setPageId(Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 获取列标识。
     *
     * @return 列标识
     */
    public Long getColumnId() {
        return columnId;
    }

    /**
     * 设置列标识。
     *
     * @param columnId 列标识
     */
    public void setColumnId(Long columnId) {
        this.columnId = columnId;
    }

    /**
     * 获取字段编码。
     *
     * @return 字段编码
     */
    public String getFieldCode() {
        return fieldCode;
    }

    /**
     * 设置字段编码。
     *
     * @param fieldCode 字段编码
     */
    public void setFieldCode(String fieldCode) {
        this.fieldCode = fieldCode;
    }

    /**
     * 获取运算符。
     *
     * @return 运算符
     */
    public String getOperator() {
        return operator;
    }

    /**
     * 设置运算符。
     *
     * @param operator 运算符
     */
    public void setOperator(String operator) {
        this.operator = operator;
    }

    /**
     * 获取值类型。
     *
     * @return 值类型
     */
    public String getValueType() {
        return valueType;
    }

    /**
     * 获取条件值数据类型。
     *
     * @return 条件值数据类型
     */
    public String getDataType() {
        return dataType;
    }

    /**
     * 设置条件值数据类型。
     *
     * @param dataType 条件值数据类型
     */
    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    /**
     * 设置值类型。
     *
     * @param valueType 值类型
     */
    public void setValueType(String valueType) {
        this.valueType = valueType;
    }

    /**
     * 获取条件值集合。
     *
     * @return 条件值集合
     */
    public List<String> getValues() {
        return values;
    }

    /**
     * 设置条件值集合。
     *
     * @param values 条件值集合
     */
    public void setValues(List<String> values) {
        this.values = values == null ? new ArrayList<>() : values;
    }
}
