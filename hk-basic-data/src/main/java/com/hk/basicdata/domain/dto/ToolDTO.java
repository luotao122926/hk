package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 工具信息请求对象。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
@Getter
@Setter
public class ToolDTO extends BaseDTO {

    /**
     * 工具标识。
     */
    private Long id;

    /**
     * 工具代码。
     */
    @NotBlank(message = "工具代码不能为空")
    @Size(max = 64, message = "工具代码不能超过64个字符")
    private String toolCode;

    /**
     * 工具名称。
     */
    @NotBlank(message = "工具名称不能为空")
    @Size(max = 100, message = "工具名称不能超过100个字符")
    private String toolName;

    /**
     * 工具到货时间。
     */
    @NotNull(message = "到货时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTime;

    /**
     * 工具到货时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTimeStart;

    /**
     * 工具到货时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTimeEnd;
}
