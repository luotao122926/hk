package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.system.enums.ColumnDataType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
    private static final long serialVersionUID = 1L;

    @TableId(value = "column_id", type = IdType.AUTO)
    private Long columnId;

    @NotNull(message = "页面不能为空")
    private Long pageId;

    /**
     * 父列节点标识，顶层节点为0。
     */
    @Excel(name = "父节点编号")
    private Long parentId;

    @Excel(name = "列编码")
    @NotBlank(message = "列编码不能为空")
    private String columnCode;

    @Excel(name = "列名称")
    @NotBlank(message = "列名称不能为空")
    private String columnName;

    /**
     * 数据类型。
     */
    @Excel(name = "数据类型")
    @NotBlank(message = "数据类型不能为空")
    @Pattern(regexp = "STRING|NUMBER|ENUM|ARRAY|API|BOOLEAN|DATE|DATA_INTERVAL|DATETIME",
            message = "数据类型仅支持 STRING、NUMBER、ENUM、ARRAY、API、BOOLEAN、DATE、DATA_INTERVAL、DATETIME")
    private String dataType = ColumnDataType.STRING.name();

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

    private Integer orderNum;

    private String status;
}
