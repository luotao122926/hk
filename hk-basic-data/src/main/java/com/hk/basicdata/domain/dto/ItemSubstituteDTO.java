package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 物料替代料关系请求对象。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
@Getter
@Setter
public class ItemSubstituteDTO extends BaseDTO {

    /**
     * 替代关系标识。
     */
    private Long id;

    /**
     * 原物料标识。
     */
    @NotNull(message = "原物料不能为空")
    private Long itemId;

    /**
     * 原物料代码。
     */
    @Size(max = 64, message = "原物料代码不能超过64个字符")
    private String itemCode;

    /**
     * 原物料名称。
     */
    @Size(max = 100, message = "原物料名称不能超过100个字符")
    private String itemName;

    /**
     * 替代料标识。
     */
    @NotNull(message = "替代料不能为空")
    private Long substituteItemId;

    /**
     * 替代料代码。
     */
    @Size(max = 64, message = "替代料代码不能超过64个字符")
    private String substituteItemCode;

    /**
     * 替代料名称。
     */
    @Size(max = 100, message = "替代料名称不能超过100个字符")
    private String substituteItemName;

    /**
     * 替代关系生效时间。
     */
    @NotNull(message = "生效时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime effectiveTime;

    /**
     * 替代关系生效时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime effectiveTimeStart;

    /**
     * 替代关系生效时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime effectiveTimeEnd;
}
