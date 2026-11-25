package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 标准工序接口响应数据。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Getter
@Setter
public class StandardRoutingVO extends BaseVO {

    /**
     * 标准工序内部标识。
     */
    private Long id;

    /**
     * 标准工序编码。
     */
    private String standardRoutingCode;

    /**
     * 标准工序名称。
     */
    private String standardRoutingName;

    /**
     * 统一启停状态。
     */
    private String status;
}
