package com.hk.system.domain.dto;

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

}
