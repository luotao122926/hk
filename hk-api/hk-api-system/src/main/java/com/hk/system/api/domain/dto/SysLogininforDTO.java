package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

/**
 * SysLogininforDTO
 */
@Getter
@Setter
public class SysLogininforDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private String remark;

    private Long infoId;

    private String userName;

    private String status;

    private String ipaddr;

    private String msg;

    private Date accessTime;
}
