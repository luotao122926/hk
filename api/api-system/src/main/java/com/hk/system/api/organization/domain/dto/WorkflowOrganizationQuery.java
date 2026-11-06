package com.hk.system.api.organization.domain.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 工作流组织目录只读查询。
 *
 * @param queryType            查询类型
 * @param userIds              用户标识集合
 * @param roleIds              角色标识集合
 * @param postIds              岗位标识集合
 * @param departmentId         部门标识
 * @param userId               基准用户标识
 * @param levels               组织层级数量
 * @param includeDirectManager 是否包含直接上级
 * @author hk
 */
public record WorkflowOrganizationQuery(
        String queryType,
        List<String> userIds,
        List<String> roleIds,
        List<String> postIds,
        String departmentId,
        String userId,
        Integer levels,
        Boolean includeDirectManager) implements Serializable {

    /**
     * 发布查询集合。
     */
    public WorkflowOrganizationQuery {
        userIds = userIds == null ? List.of() : List.copyOf(userIds);
        roleIds = roleIds == null ? List.of() : List.copyOf(roleIds);
        postIds = postIds == null ? List.of() : List.copyOf(postIds);
    }
}
