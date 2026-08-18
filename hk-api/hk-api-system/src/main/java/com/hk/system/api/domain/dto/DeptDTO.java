package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.Dept;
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
 * 部门数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class DeptDTO extends BaseDTO {
    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 部门标识。
     */
    private Long deptId;

    /**
     * 父部门标识。
     */
    private Long parentId;

    /**
     * 祖级部门路径。
     */
    private String ancestors;

    /**
     * 部门名称。
     */
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 30, message = "部门名称长度不能超过30个字符")
    private String deptName;

    /**
     * 显示顺序。
     */
    @NotNull(message = "显示顺序不能为空")
    private Integer orderNum;

    /**
     * 部门负责人。
     */
    private String leader;

    /**
     * 联系电话。
     */
    @Size(max = 11, message = "联系电话长度不能超过11个字符")
    private String phone;

    /**
     * 联系邮箱。
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过50个字符")
    private String email;

    /**
     * 删除标志。
     */
    private String delFlag;

    /**
     * 父部门名称。
     */
    private String parentName;

    /**
     * 子部门集合。
     */
    private List<Dept> children = new ArrayList<>();
}
