package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * LogininforVO
 */
@Getter
@Setter
public class LogininforVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    private Long infoId;

    private String userName;

    private String status;

    private String ipaddr;

    private String msg;

    private Date accessTime;
}
