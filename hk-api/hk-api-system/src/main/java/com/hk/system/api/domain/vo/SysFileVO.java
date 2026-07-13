package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.*;
import lombok.Getter;
import lombok.Setter;

/**
 * SysFileVO
 */
@Getter
@Setter
public class SysFileVO extends BaseVO {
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
