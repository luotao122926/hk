package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

/**
 * SysLogininforVO
 */
@Getter
@Setter
public class SysLogininforVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    private Long infoId;

    private String userName;

    private String status;

    private String ipaddr;

    private String msg;

    private Date accessTime;
}
