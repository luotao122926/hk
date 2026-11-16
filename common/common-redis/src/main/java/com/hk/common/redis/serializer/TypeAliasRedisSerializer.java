package com.hk.common.redis.serializer;

import org.springframework.data.redis.serializer.RedisSerializer;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 在读取历史缓存时替换明确登记的类型元数据，写入仍使用标准 JSON 序列化器。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
public final class TypeAliasRedisSerializer implements RedisSerializer<Object> {

    /**
     * 标准 JSON 序列化器。
     */
    private final RedisSerializer<Object> delegate;

    /**
     * 允许迁移的类型名称。
     */
    private final Map<String, String> aliases;

    /**
     * 仅匹配 JSON 的类型属性，避免替换普通业务字符串。
     */
    private final Pattern typeProperty;

    /**
     * 创建缓存兼容序列化器。
     *
     * @param delegate 标准 JSON 序列化器
     * @param aliases 已登记的类型映射
     */
    public TypeAliasRedisSerializer(RedisSerializer<Object> delegate, Map<String, String> aliases) {
        this.delegate = Objects.requireNonNull(delegate);
        this.aliases = Map.copyOf(aliases);
        String names = aliases.keySet().stream().map(Pattern::quote).collect(Collectors.joining("|"));
        this.typeProperty = Pattern.compile("(\"@class\"\\s*:\\s*\")(" + names + ")(\")");
    }

    /**
     * 使用标准格式写入新缓存。
     *
     * @param value 缓存对象
     * @return JSON 字节
     */
    @Override
    public byte[] serialize(Object value) {
        return delegate.serialize(value);
    }

    /**
     * 兼容历史类型名称后还原缓存对象，不改变普通字段值。
     *
     * @param bytes 历史或当前 JSON 字节
     * @return 还原的缓存对象
     */
    @Override
    public Object deserialize(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || aliases.isEmpty()) {
            return delegate.deserialize(bytes);
        }
        String json = new String(bytes, StandardCharsets.UTF_8);
        Matcher matcher = typeProperty.matcher(json);
        if (!matcher.find()) {
            return delegate.deserialize(bytes);
        }
        String migrated = matcher.replaceAll(match -> Matcher.quoteReplacement(
                match.group(1) + aliases.get(match.group(2)) + match.group(3)));
        return delegate.deserialize(migrated.getBytes(StandardCharsets.UTF_8));
    }
}
