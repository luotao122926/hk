package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.SysDept;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = "部门名称不能为空")
    @Size(max = 30, message = "部门名称长度不能超过30个字符")
    private String deptName;

    @NotNull(message = "显示顺序不能为空")
    private Integer orderNum;

    /**
     * 璐熻矗浜?
     */
    private String leader;

    @Size(max = 11, message = "联系电话长度不能超过11个字符")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过50个字符")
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
