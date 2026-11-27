package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 工艺路径接口响应数据。
 *
 * @author hk
 * @date 2026-11-27 09:00:00
 */
@Getter
@Setter
public class RoutingVO extends BaseVO {

    /**
     * 工艺路径内部标识。
     */
    private Long id;

    /**
     * 工艺路径编码。
     */
    private String routingCode;

    /**
     * 工艺路径名称。
     */
    private String routingName;

    /**
     * 统一启停状态。
     */
    private String status;

    /**
     * 完整工艺路径的步骤列表，按顺序号升序排列。
     */
    private List<RoutingStepVO> routingStepList = List.of();
}
