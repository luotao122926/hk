package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * Response view for a system.
 */
@Getter
@Setter
public class SysSystemVO extends BaseVO {
    private Long systemId;
    private String systemCode;
    private String systemName;
    private String icon;
    private String path;
    private Integer orderNum;
    private String status;

    /** Associated menu identifiers. */
    private Long[] menuIds;
}
