package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 数据权限页面列条件实体。
 *
 * @author hk
 * @date 2026-10-14 13:20:00
 */
@Getter
@Setter
@TableName("sys_data_scope_column")
public class DataScopeColumn extends BaseEntity {

    /**
     * 条件标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 数据权限主表标识。
     */
    private Long dataScopeId;

    /**
     * 数据权限规则名称快照。
     */
    private String scopeName;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 页面名称快照。
     */
    private String pageName;

    /**
     * 列标识。
     */
    private Long columnId;

    /**
     * 列名称快照。
     */
    private String columnLabel;

    /**
     * 后端字段编码。
     */
    private String fieldCode;

    /**
     * 字段数据类型快照。
     */
    private String dataType;

    /**
     * 字段数据来源快照。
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
     * 条件值 JSON 内容。
     */
    private String valueContent;

    /**
     * 条件展示标签 JSON 内容。
     */
    private String valueLabels;

    /**
     * 条件排序号。
     */
    private Integer orderNum;

    /**
     * 启用状态，0 启用、1 停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

}

