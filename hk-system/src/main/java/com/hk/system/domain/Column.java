package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.DataType;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面列定义实体。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
@Getter
@Setter
@TableName("sys_column")
public class Column extends BaseEntity {

    /**
     * 列标识。
     */
    @TableId(value = "column_id", type = IdType.AUTO)
    private Long columnId;

    /**
     * 所属页面标识。
     */
    @NotNull(message = "页面不能为空")
    private Long pageId;

    /**
     * 父列节点标识，顶层节点为0。
     */
    @Excel(name = "父节点编号")
    private Long parentId;

    /**
     * 上级列编码快照。
     */
    private String parentColumnCode;

    /**
     * 上级列名称快照。
     */
    private String parentColumnName;

    /**
     * 列编码。
     */
    @Excel(name = "列编码")
    @NotBlank(message = "列编码不能为空")
    private String columnCode;

    /**
     * 列名称。
     */
    @Excel(name = "列名称")
    @NotBlank(message = "列名称不能为空")
    private String columnName;

    /**
     * 数据类型。
     */
    @Excel(name = "数据类型")
    @NotBlank(message = "数据类型不能为空")
    @EnumValue(value = DataType.class, message = "数据类型不受支持")
    private String dataType = DataType.STRING.name();

    /**
     * 枚举缓存键、静态选项数组或 API 网关相对路径。
     */
    @Excel(name = "数据来源")
    @Size(max = 10000, message = "数据来源长度不能超过10000个字符")
    private String dataSource;

    /**
     * API 数据来源的请求参数配置。
     */
    @Excel(name = "数据来源参数")
    private String dataSourceParams;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    /**
     * 页面名称快照。
     */
    private String pageName;

}
