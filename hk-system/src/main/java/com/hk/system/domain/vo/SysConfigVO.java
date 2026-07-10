package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SysConfigVO extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long configId;
    private String configName;
    private String configKey;
    private String configValue;
    private String configType;
}
