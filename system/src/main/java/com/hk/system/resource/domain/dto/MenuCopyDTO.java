package com.hk.system.resource.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜单关联复制请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-19 10:05:00
 */
@Getter
@Setter
public class MenuCopyDTO {

    /**
     * 来源系统标识。
     */
    @NotNull(message = "来源系统不能为空")
    private Long sourceSystemId;

    /**
     * 目标系统标识。
     */
    @NotNull(message = "目标系统不能为空")
    private Long targetSystemId;
}
