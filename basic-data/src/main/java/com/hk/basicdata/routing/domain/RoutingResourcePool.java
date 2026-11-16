package com.hk.basicdata.routing.domain;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 工序资源池关联实体。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Getter
@Setter
@TableName("routing_resource_pool")
public class RoutingResourcePool extends BaseEntity {

    /**
     * 工序标识。
     */
    private Long routingId;

    /**
     * 工序编码快照。
     */
    private String routingCode;

    /**
     * 工序名称快照。
     */
    private String routingName;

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
