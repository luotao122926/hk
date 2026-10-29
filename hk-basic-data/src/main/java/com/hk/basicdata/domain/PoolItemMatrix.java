package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 消耗矩阵数据库实体。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Getter
@Setter
@TableName("pool_item_matrix")
public class PoolItemMatrix extends BaseEntity {

    /**
     * 记录标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    private String poolCode;

    /**
     * 资源池名称。
     */
    private String poolName;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 单件标准工时。
     */
    private BigDecimal stdHoursPerUnit;

    /**
     * 准备时间。
     */
    private BigDecimal setupTime;

    /**
     * 良率。
     */
    private BigDecimal yieldRate;

    /**
     * 换型成本。
     */
    private BigDecimal changeoverCost;

    /**
     * 启停状态。
     */
    private String status;

}
