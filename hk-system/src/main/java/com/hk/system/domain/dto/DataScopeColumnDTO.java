package com.hk.system.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 数据权限页面列条件请求对象。
 *
 * @author hk
 * @date 2026-10-14 13:20:00
 */
@Getter
@Setter
public class DataScopeColumnDTO extends BaseDTO {

    /**
     * 条件标识。
     */
    private Long id;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 页面名称。
     */
    private String pageName;

    /**
     * 列标识。
     */
    private Long columnId;

    /**
     * 列名称。
     */
    private String columnLabel;

    /**
     * 后端字段编码。
     */
    private String fieldCode;

    /**
     * 字段数据类型。
     */
    private String dataType;

    /**
     * 字段数据来源。
     */
    private String dataSource;

    /**
     * 条件运算符。
     */
    private String operator;

    /**
     * 条件值类型。
     */
    private String valueType;

    /**
     * 条件值集合。
     */
    private List<String> valueContent;

    /**
     * 条件值展示标签集合。
     */
    private List<String> valueLabels;

    /**
     * 条件排序号。
     */
    private Integer orderNum;

    /**
     * 数据权限规则名称快照。
     */
    private String scopeName;

    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
