package com.hk.system.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 按钮请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class BtnDTO extends BaseDTO {

    /**
     * 按钮标识。
     */
    private Long btnId;

    /**
     * 按钮名称。
     */
    @NotBlank(message = "按钮名称不能为空")
    private String btnName;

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
