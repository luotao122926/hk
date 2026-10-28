package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 角色数据权限保存请求对象。
 *
 * @author hk
 * @date 2026-10-14 13:20:00
 */
@Getter
@Setter
public class DataScopeDTO extends BaseDTO {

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
    private List<Long> deptIds;

    /**
     * 自定义部门是否包含下级。
     */
    private Boolean includeChildren;

    /**
     * 页面列过滤条件集合。
     */
    private List<DataScopeColumnDTO> columns;

}
