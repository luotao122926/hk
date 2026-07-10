package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SysPostVO extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long postId;
    private String postCode;
    private String postName;
    private Integer postSort;
    private String status;
    private boolean flag = false;
}
