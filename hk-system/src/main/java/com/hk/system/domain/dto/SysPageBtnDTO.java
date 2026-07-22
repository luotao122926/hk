package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * Page-button relation transfer object.
 */
@Getter
@Setter
public class SysPageBtnDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private Long systemId;

    private Long menuId;

    private Long pageId;

    private Long btnId;
}
