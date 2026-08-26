package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门信息视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class DeptVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 部门标识。
     */
    private Long deptId;

    /**
     * 父部门标识。
     */
    private Long parentId;

    /**
     * 上级部门。
     */
    private DeptVO parent;

    /**
     * 祖级部门列表。
     */
    private String ancestors;

    /**
     * 部门名称。
     */
    private String deptName;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 负责人。
     */
    private String leader;

    /**
     * 联系电话。
     */
    private String phone;

    /**
     * 联系邮箱。
     */
    private String email;

    /**
     * 部门状态。
     */
    private String status;

    /**
     * 删除标志。
     */
    private String delFlag;

    /**
     * 父部门名称。
     */
    private String parentName;

    /**
     * 子部门列表。
     */
    private List<DeptVO> children = new ArrayList<>();
}
