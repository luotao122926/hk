package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;


/**
 * 角色信息视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class RoleVO extends BaseVO {

    private static final long serialVersionUID = 1L;

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 角色名称。
     */
    private String roleName;

    /**
     * 角色权限字符。
     */
    private String roleKey;

    /**
     * 角色显示顺序。
     */
    private Integer roleSort;

    /**
     * 数据权限范围。
     */
    private String dataScope;

    /**
     * 菜单树选择项是否关联显示。
     */
    private boolean menuCheckStrictly;

    /**
     * 部门树选择项是否关联显示。
     */
    private boolean deptCheckStrictly;

    /**
     * 角色状态。
     */
    private String status;

    /**
     * 删除标志。
     */
    private String delFlag;

    /**
     * 用户是否已关联此角色。
     */
    private boolean flag = false;

    /**
     * 菜单标识集合。
     */
    private Long[] menuIds;

    /**
     * 系统标识集合。
     */
    private Long[] systemIds;

    /**
     * 页面标识集合。
     */
    private Long[] pageIds;

    /**
     * 按钮标识集合。
     */
    private Long[] btnIds;

    /**
     * 已授权的列标识集合。
     */
    private Long[] columnIds;

    /**
     * 角色允许访问的租户标识集合。
     */
    private Long[] tenantIds;

    /**
     * 部门标识集合。
     */
    private Long[] deptIds;

}
