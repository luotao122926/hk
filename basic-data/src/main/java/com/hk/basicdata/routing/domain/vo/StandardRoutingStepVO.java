package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 标准工艺路径步骤响应模型
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Getter
@Setter
public class StandardRoutingStepVO extends BaseVO {

    /**
     * 路径行技术主键。
     */
    private Long id;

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

    /**
     * 统一启停状态。
     */
    private String status;
}
