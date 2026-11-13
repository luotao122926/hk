package com.hk.common.redis.config;

import com.hk.common.redis.serializer.RedisTypeAliases;
import com.hk.common.redis.serializer.TypeAliasRedisSerializer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Redis 自动配置。
 *
 * @author hk
 * @date 2026-08-02 12:10:00
 */
@AutoConfiguration(before = DataRedisAutoConfiguration.class)
@EnableCaching
public class RedisConfig {

    /**
     * 使用 Spring Boot 管理的连接工厂创建唯一 Redis 操作模板。
     *
     * @param connectionFactory Redis 连接工厂
     * @return 项目 Redis 操作模板
     */
    public StringRedisTemplate redisTemplate(RedisConnectionFactory connectionFactory) {
        return createTemplate(connectionFactory, RedisSerializer.json());
    }

    /**
     * 创建支持已登记历史类型映射的共享模板。
     *
     * @param connectionFactory Redis 连接工厂
     * @param providers 各模块声明的历史类型映射
     * @return 项目共享 Redis 模板
     */
    @Bean(name = {"redisTemplate", "stringRedisTemplate"})
    public StringRedisTemplate redisTemplate(RedisConnectionFactory connectionFactory,
                                            ObjectProvider<RedisTypeAliases> providers) {
        Map<String, String> aliases = new LinkedHashMap<>();
        providers.orderedStream().forEach(provider -> provider.aliases().forEach((oldName, newName) -> {
            String existing = aliases.putIfAbsent(oldName, newName);
            if (existing != null && !existing.equals(newName)) {
                throw new IllegalStateException("缓存类型迁移规则冲突：" + oldName);
            }
        }));
        RedisSerializer<Object> serializer = RedisSerializer.json();
        if (!aliases.isEmpty()) {
            serializer = new TypeAliasRedisSerializer(serializer, aliases);
        }
        return createTemplate(connectionFactory, serializer);
    }

    /**
     * 为键、值及哈希字段安装一致的序列化配置。
     *
     * @param connectionFactory Redis 连接工厂
     * @param valueSerializer 值序列化器
     * @return 完成配置的模板
     */
    private StringRedisTemplate createTemplate(RedisConnectionFactory connectionFactory,
                                              RedisSerializer<Object> valueSerializer) {
        RedisSerializer<String> keySerializer = RedisSerializer.string();
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(keySerializer);
        template.setValueSerializer(valueSerializer);
        template.setHashKeySerializer(keySerializer);
        template.setHashValueSerializer(valueSerializer);
        template.setDefaultSerializer(valueSerializer);
        return template;
    }
}
