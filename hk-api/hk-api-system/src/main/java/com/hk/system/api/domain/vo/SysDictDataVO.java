package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.*;
import lombok.Getter;
import lombok.Setter;

/**
 * SysDictDataVO
 */
@Getter
@Setter
public class SysDictDataVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    private Long dictCode;

    private Long dictSort;

    private String dictLabel;

    private String dictValue;

    private String dictType;

    private String cssClass;

    /**
    * 琛ㄦ牸瀛楀吀鏍峰紡
    */
    private String listClass;

    private String isDefault;

    private String status;
}
