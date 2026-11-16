package com.hk.system.resource.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 按钮权限表 sys_btn
 */
@Getter
@Setter
@TableName("sys_btn")
public class Btn extends BaseEntity {

    /**
     * 按钮名称。
     */
    @Excel(name = "按钮名称")
    @NotBlank(message = "按钮名称不能为空")
    private String btnName;

    /**
     * 所属页面标识。
     */
    @NotNull(message = "页面不能为空")
    private Long pageId;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 页面名称快照。
     */
    private String pageName;

    /**
     * 获取业务状态，并按当前业务规则校验。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
