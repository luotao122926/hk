package com.hk.system.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.*;
import lombok.Getter;
import lombok.Setter;

/**
 * SysFileDTO
 */
@Getter
@Setter
public class SysFileDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    /**
    * 鏂囦欢鍚嶇О
    */
    private String name;

    /**
    * 鏂囦欢鍦板潃
    */
    private String url;
}
