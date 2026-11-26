package com.hk.mps.routing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 物料工艺路线中的工艺段周期实体。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Getter
@Setter
@TableName("item_routing_stage")
public class ItemRoutingStage extends BaseEntity {

    /**
     * 关联物料默认主键快照。
     */
    private Long itemId;

    /**
     * 物料编码，来源物料主数据。
     */
    private String itemCode;

    /**
     * 物料名称快照。
     */
    private String itemName;

    /**
     * 工艺路线版本，同一物料可维护多个版本。
     */
    private String routingVersion;

    /**
     * 关联工艺段默认主键快照。
     */
    private Long processSegmentId;

    /**
     * 工艺段编码，来源工艺段主数据。
     */
    private String processSegmentCode;

    /**
     * 工艺段名称快照。
     */
    private String processSegmentName;

    /**
     * 该物料在当前工艺段的周期天数，支持小数。
     */
    private BigDecimal cycleDays;
}
