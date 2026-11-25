package com.hk.basicdata.routing.domain;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 标准工序资源池关联实体。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Getter
@Setter
@TableName("standard_routing_resource_pool")
public class StandardRoutingResourcePool extends BaseEntity {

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

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    private String poolCode;

    /**
     * 资源池名称快照。
     */
    private String poolName;

    /**
     * 主备优先级。
     */
    private String priorityFlag;
}
