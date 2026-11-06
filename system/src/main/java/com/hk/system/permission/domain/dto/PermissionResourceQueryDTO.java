package com.hk.system.permission.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 登录资源批量加载条件，仅由服务端根据当前用户生成。
 *
 * @author hk
 * @date 2026-11-06 10:30:54
 */
@Getter
@Setter
public class PermissionResourceQueryDTO extends BaseDTO {

    /**
     * 当前用户的有效角色标识，多个角色的资源授权取并集。
     */
    private List<Long> roleIds = List.of();

    /**
     * 是否为超级管理员，管理员仍受平台类型和资源启停状态约束。
     */
    private boolean allAccess;

    /**
     * 当前用户所属的平台类型。
     */
    private String systemType;

    /**
     * 上一阶段已确认有效且已授权的系统标识，用于限定菜单查询范围。
     */
    private List<Long> systemIds = List.of();

    /**
     * 上一阶段已确认的菜单或页面上下文，用于限定下一层资源查询范围。
     */
    private List<ResourceContext> contexts = List.of();

    /**
     * 逐层传递的已授权资源上下文，菜单阶段的页面标识为空。
     *
     * @author hk
     * @date 2026-11-06 10:30:54
     */
    @Getter
    @Setter
    @AllArgsConstructor
    public static class ResourceContext {

        /**
         * 已授权资源所属的系统标识。
         */
        private Long systemId;

        /**
         * 已授权资源挂载的菜单标识。
         */
        private Long menuId;

        /**
         * 已授权的页面标识，查询菜单下页面时为空。
         */
        private Long pageId;
    }
}
