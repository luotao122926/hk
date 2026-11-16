package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 工序接口响应数据。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Getter
@Setter
public class RoutingVO extends BaseVO {

    /**
     * 工序内部标识。
     */
    private Long id;

    /**
     * 工序编码。
     */
    private String routingCode;

    /**
     * 工序名称。
     */
    private String routingName;

    /**
     * 统一启停状态。
     */
    private String status;
}
