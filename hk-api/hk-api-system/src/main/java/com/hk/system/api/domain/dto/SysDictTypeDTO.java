package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

/**
 * SysDictTypeDTO
 */
@Getter
@Setter
public class SysDictTypeDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private String remark;

    private Long dictId;

    private String dictName;

    private String dictType;

    private String status;
}
