package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * Menu-page relation transfer object.
 */
@Getter
@Setter
public class SysMenuPageDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private Long systemId;

    private Long menuId;

    private Long pageId;
}
