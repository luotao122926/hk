package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * Response view for a system.
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
@Getter
@Setter
public class SystemVO extends BaseVO {
    /**
     * System identifier.
     */
    private Long systemId;
    /**
     * System code.
     */
    private String systemCode;
    /**
     * System display name.
     */
    private String systemName;
    /**
     * System type: 0 for system management, 1 for business platform.
     */
    private String systemType;
    /**
     * System icon identifier.
     */
    private String icon;
    /**
     * System entry route.
     */
    private String path;
    /**
     * Display order.
     */
    private Integer orderNum;
    /**
     * Enabled status.
     */
    private String status;

    /**
     * Associated menu identifiers.
     */
    private Long[] menuIds;
}
