package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 工艺路径步骤响应模型
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Getter
@Setter
public class RoutingStepVO extends BaseVO {

    /**
     * 路径行技术主键。
     */
    private Long id;

    /**
     * 工艺路径编号，同一编号的行组成一条路径。
     */
    private String routingStepCode;

    /**
     * 路径内顺序号，小号先做。
     */
    private Integer seqNo;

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
     * 统一启停状态。
     */
    private String status;
}
