package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.SysDept;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * SysDeptDTO
 */
@Getter
@Setter
public class SysDeptDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private String remark;

    /**
     * 閮ㄩ棬ID
     */
    private Long deptId;

    /**
     * 鐖堕儴闂↖D
     */
    private Long parentId;

    /**
     * 绁栫骇鍒楄〃
     */
    private String ancestors;

    private String deptName;

    private Integer orderNum;

    /**
     * 璐熻矗浜?
     */
    private String leader;

    private String phone;

    private String email;

    /**
     * 閮ㄩ棬鐘舵€?
     */
    private String status;

    /**
     * 鍒犻櫎鏍囧織
     */
    private String delFlag;

    /**
     * 鐖堕儴闂ㄥ悕绉?
     */
    private String parentName;

    /**
     * 瀛愰儴闂?
     */
    private List<SysDept> children = new ArrayList<SysDept>();
}
