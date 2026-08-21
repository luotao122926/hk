package com.hk.common.redis.configure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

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
    @Bean(name = {"redisTemplate", "stringRedisTemplate"})
    public StringRedisTemplate redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisSerializer<String> keySerializer = RedisSerializer.string();
        RedisSerializer<Object> valueSerializer = RedisSerializer.json();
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
