package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SysDictTypeVO extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long dictId;
    private String dictName;
    private String dictType;
    private String status;
}
