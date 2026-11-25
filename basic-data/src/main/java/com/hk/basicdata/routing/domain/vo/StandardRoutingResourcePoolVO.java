package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 标准工序资源池响应模型。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Getter
@Setter
public class StandardRoutingResourcePoolVO extends BaseVO {

    /**
     * 关联技术主键。
     */
    private Long id;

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

    /**
     * 统一启停状态。
     */
    private String status;
}
