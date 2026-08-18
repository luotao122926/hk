package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * DictTypeVO
 */
@Getter
@Setter
public class DictTypeVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    private Long dictId;

    private String dictName;

    private String dictType;

    private String status;
}
