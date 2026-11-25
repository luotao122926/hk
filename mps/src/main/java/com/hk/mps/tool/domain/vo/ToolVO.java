package com.hk.mps.tool.domain.vo;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.hk.common.core.web.domain.BaseVO;

/**
 * 模具工装接口响应。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@Getter
@Setter
public class ToolVO extends BaseVO {

    /**
     * 默认技术主键。
     */
    private Long id;

    /**
     * 类型。
     */
    private String toolType;

    /**
     * 编码。
     */
    private String toolCode;

    /**
     * 名称。
     */
    private String toolName;

    /**
     * 可用数量。
     */
    private Integer availableQty;

    /**
     * 投产比，可空。
     */
    private BigDecimal productionRatio;

    /**
     * 启停状态。
     */
    private String status;
}
