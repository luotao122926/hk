package com.hk.common.redis.serializer;

import java.util.Map;

/**
 * 缓存对象迁移后的类型名称映射，由使用缓存的模块提供兼容规则。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
public interface RedisTypeAliases {

    /**
     * 获取旧全限定类型名到新全限定类型名的映射。
     *
     * @return 缓存类型兼容映射
     */
    Map<String, String> aliases();
}
