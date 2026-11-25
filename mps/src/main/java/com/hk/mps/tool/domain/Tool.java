package com.hk.mps.tool.domain;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;

/**
 * 模具工装数据库实体。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@Getter
@Setter
@TableName("tool")
public class Tool extends BaseEntity {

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
}
