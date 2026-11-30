package com.hk.basicdata.resource.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 资源池视图对象。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
public class ResourcePoolVO extends BaseVO {

    /**
     * 资源池标识。
     */
    private Long id;

    /**
     * 资源池编码。
     */
    private String poolCode;

    /**
     * 资源池名称。
     */
    private String poolName;

    /**
     * 资源池类型，设备组、产线或外协。
     */
    private String poolType;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点编码。
     */
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 是否关键资源，决定是否参与粗能力验算。
     */
    private String criticalResourceFlag;

    /**
     * 数据状态，0启用、1停用。
     */
    private String status;

    /**
     * 资源池下的资源列表，无可见资源时返回空列表。
     */
    private List<ResourceVO> resourceList = List.of();
}
