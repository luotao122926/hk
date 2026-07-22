package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * Button transfer object.
 */
@Getter
@Setter
public class SysBtnDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private Long btnId;

    private String btnName;

    private Long pageId;

    private Integer orderNum;

    private String status;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新者
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 备注
     */
    private String remark;
}
