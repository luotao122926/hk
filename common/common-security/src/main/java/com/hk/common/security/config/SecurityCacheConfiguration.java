package com.hk.common.security.config;

import com.hk.common.redis.config.RedisConfig;
import com.hk.common.redis.serializer.RedisTypeAliases;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 安全对象迁移后的缓存类型兼容配置，避免已有会话因类名变化而失效。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
@AutoConfiguration(before = RedisConfig.class)
public class SecurityCacheConfiguration {

    /**
     * 登记权限快照和资源树的历史类型名称，包括资源树内部节点。
     *
     * @return 历史缓存类型映射
     */
    @Bean
    public RedisTypeAliases securityCacheTypeAliases() {
        Map<String, String> aliases = new LinkedHashMap<>();
        for (String name : new String[]{"DataScopePermission", "DataScopePermissionBranch", "DataPermissionConditionSnapshot"}) {
            aliases.put("com.hk.common.core.model." + name, "com.hk.common.security.permission.model." + name);
        }
        String oldResource = "com.hk.system.api.model.PermissionResource";
        String newResource = "com.hk.common.security.permission.model.PermissionResource";
        aliases.put(oldResource, newResource);
        for (String name : new String[]{"SystemResource", "MenuResource", "PageResource", "BtnResource", "ColumnResource"}) {
            aliases.put(oldResource + "$" + name, newResource + "$" + name);
        }
        return () -> Map.copyOf(aliases);
    }
}
