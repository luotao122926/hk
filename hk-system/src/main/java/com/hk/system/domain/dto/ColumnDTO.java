package com.hk.system.domain.dto;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.DataType;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 页面列数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class ColumnDTO extends BaseDTO {

    /**
     * 页面列标识。
     */
    private Long columnId;

    /**
     * 所属页面标识。
     */
    @NotNull(message = "页面不能为空")
    private Long pageId;

    /**
     * 页面名称快照。
     */
    private String pageName;

    /**
     * 父列节点标识，顶层节点为0。
     */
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
     * 页面列编码。
     */
    @NotBlank(message = "列编码不能为空")
    private String columnCode;

    /**
     * 页面列名称。
     */
    @NotBlank(message = "列名称不能为空")
    private String columnName;

    /**
     * 数据类型。
     */
    @NotBlank(message = "数据类型不能为空")
    @EnumValue(value = DataType.class, message = "数据类型不受支持")
    private String dataType;

    /**
     * 枚举缓存键、静态选项数组或 API 网关相对路径。
     */
    @Size(max = 10000, message = "数据来源长度不能超过10000个字符")
    private String dataSource;

    /**
     * API 数据来源的请求参数配置。
     */
    private String dataSourceParams;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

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
