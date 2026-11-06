package com.hk.workflow.domain.assignee;

import java.util.List;

/**
 * 工作流核心审批规则读取组织目录的端口。
 *
 * @author hk
 */
public interface OrganizationDirectoryPort {

    /**
     * @param query 组织目录查询
     * @return 有效人员列表
     */
    List<OrganizationUser> resolve(OrganizationQuery query);

    /**
     * 组织目录查询。
     *
     * @param queryType            查询类型
     * @param userIds              用户标识
     * @param roleIds              角色标识
     * @param postIds              岗位标识
     * @param departmentId         部门标识
     * @param userId               基准用户标识
     * @param levels               组织层级
     * @param includeDirectManager 是否包含直接上级
     * @author hk
     */
    record OrganizationQuery(String queryType, List<String> userIds, List<String> roleIds,
                             List<String> postIds, String departmentId, String userId,
                             Integer levels, Boolean includeDirectManager) {
        public OrganizationQuery {
            userIds = userIds == null ? List.of() : List.copyOf(userIds);
            roleIds = roleIds == null ? List.of() : List.copyOf(roleIds);
            postIds = postIds == null ? List.of() : List.copyOf(postIds);
        }
    }

    /**
     * 有效组织人员。
     *
     * @param userId         用户标识
     * @param userName       用户账号
     * @param displayName    用户名称
     * @param departmentId   部门标识
     * @param departmentName 部门名称
     * @author hk
     */
    record OrganizationUser(String userId, String userName, String displayName, String departmentId,
                            String departmentName) {

        /**
         * 创建不携带部门名称的人员投影。
         *
         * @param userId       用户标识
         * @param userName     用户账号
         * @param displayName  用户名称
         * @param departmentId 部门标识
         */
        public OrganizationUser(String userId, String userName, String displayName, String departmentId) {
            this(userId, userName, displayName, departmentId, null);
        }
    }
}
