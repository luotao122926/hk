package com.hk.basicdata.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 工具信息响应对象。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
@Getter
@Setter
public class ToolVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 工具标识。
     */
    private Long id;

    /**
     * 工具代码。
     */
    private String toolCode;

    /**
     * 工具名称。
     */
    private String toolName;

    /**
     * 工具到货时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTime;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
