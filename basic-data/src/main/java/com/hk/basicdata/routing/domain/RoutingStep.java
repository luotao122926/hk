package com.hk.basicdata.routing.domain;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 工艺路径步骤持久化实体。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@Getter
@Setter
@TableName("routing_step")
public class RoutingStep extends BaseEntity {

    /**
     * 工艺路径主键，引用routing.id。
     */
    private Long routingId;

    /**
     * 工艺路径编码快照。
     */
    private String routingCode;

    /**
     * 工艺路径名称快照。
     */
    private String routingName;

    /**
     * 工序主键，引用operation.id。
     */
    private Long operationId;

    /**
     * 工序编码快照。
     */
    private String operationCode;

    /**
     * 工序名称快照。
     */
    private String operationName;

    /**
     * 路径内顺序号，范围为1至9999。
     */
    private Integer seqNo;

    /**
     * 喷砂层数
     */
    private Integer sandblastingNumber;

    /**
     * 喷砂时间（分钟）
     */
    private Integer sandblastingTime;

    /**
     * 干燥时间（小时）
     */
    private Integer dryTime;
}
