package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.*;
import lombok.Getter;
import lombok.Setter;

/**
 * SysDictTypeVO
 */
@Getter
@Setter
public class SysDictTypeVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    private Long dictId;

    private String dictName;

    private String dictType;

    private String status;
}
