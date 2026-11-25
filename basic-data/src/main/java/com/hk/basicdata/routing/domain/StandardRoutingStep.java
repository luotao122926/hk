package com.hk.basicdata.routing.domain;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 标准工艺路径步骤持久化实体
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Getter
@Setter
@TableName("standard_routing_step")
public class StandardRoutingStep extends BaseEntity {

    /**
     * 标准工艺路径编号，同一编号的行组成一条路径。
     */
    private String standardRoutingStepCode;

    /**
     * 路径内顺序号，小号先做。
     */
    private Integer seqNo;

    /**
     * 标准工序标识。
     */
    private Long standardRoutingId;

    /**
     * 标准工序编码快照。
     */
    private String standardRoutingCode;

    /**
     * 标准工序名称快照。
     */
    private String standardRoutingName;
}
