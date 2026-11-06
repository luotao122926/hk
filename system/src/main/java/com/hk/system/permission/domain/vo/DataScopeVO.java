package com.hk.system.permission.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色数据权限视图对象。
 *
 * @author hk
 * @date 2026-10-14 13:20:00
 */
@Getter
@Setter
public class DataScopeVO extends BaseVO {

    /**
     * 数据权限标识。
     */
    private Long id;

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 角色权限编码快照。
     */
    private String roleKey;

    /**
     * 角色名称快照。
     */
    private String roleName;

    /**
     * 权限名称。
     */
    private String scopeName;

    /**
     * 数据范围类型。
     */
    private String dataScope;

    /**
     * 自定义部门标识集合。
     */
    private List<Long> deptIds = new ArrayList<>();

    /**
     * 自定义部门是否包含下级。
     */
    private Boolean includeChildren;

    /**
     * 关联的页面列条件。
     */
    private List<DataScopeColumnVO> columns = new ArrayList<>();

    /**
     * 业务状态。
     */
    private String status;

}
