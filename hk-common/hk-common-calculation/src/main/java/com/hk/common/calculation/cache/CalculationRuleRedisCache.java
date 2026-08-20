package com.hk.common.calculation.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.common.calculation.constant.CalculationCacheConstants;
import com.hk.common.calculation.model.CalculationRuleDefinition;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.redis.service.RedisService;

import java.util.Collection;
import java.util.List;

/**
 * 计算规则 Redis 缓存访问器。
 *
 * @author hk
 * @date 2026-08-19 17:00:00
 */
public class CalculationRuleRedisCache {

    /**
     * Redis 公共服务。
     */
    private final RedisService redisService;

    /**
     * JSON 对象转换器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建计算规则缓存访问器。
     *
     * @param redisService Redis 公共服务
     * @param objectMapper JSON 对象转换器
     */
    public CalculationRuleRedisCache(RedisService redisService, ObjectMapper objectMapper) {
        this.redisService = redisService;
        this.objectMapper = objectMapper;
    }

    /**
     * 根据规则编码读取缓存定义。
     *
     * @param ruleCode 规则编码
     * @return 缓存规则，不存在时返回空
     */
    public CalculationRuleDefinition get(String ruleCode) {
        String json = redisService.getCacheObject(buildKey(ruleCode));
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, CalculationRuleDefinition.class);
        } catch (JsonProcessingException exception) {
            throw new ServiceException("计算规则缓存数据格式错误：" + ruleCode);
        }
    }

    /**
     * 写入或覆盖一条计算规则。
     *
     * @param definition 计算规则定义
     */
    public void put(CalculationRuleDefinition definition) {
        try {
            redisService.setCacheObject(buildKey(definition.getRuleCode()), objectMapper.writeValueAsString(definition));
        } catch (JsonProcessingException exception) {
            throw new ServiceException("计算规则缓存序列化失败：" + definition.getRuleCode());
        }
    }

    /**
     * 批量写入计算规则。
     *
     * @param definitions 计算规则定义集合
     */
    public void putAll(List<CalculationRuleDefinition> definitions) {
        definitions.forEach(this::put);
    }

    /**
     * 删除一条计算规则。
     *
     * @param ruleCode 规则编码
     */
    public void evict(String ruleCode) {
        redisService.deleteObject(buildKey(ruleCode));
    }

    /**
     * 清空全部计算规则缓存。
     */
    public void clear() {
        Collection<String> keys = redisService.keys(CalculationCacheConstants.RULE_KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisService.deleteObject(keys);
        }
    }

    /**
     * 构建规则缓存键。
     *
     * @param ruleCode 规则编码
     * @return Redis 缓存键
     */
    private String buildKey(String ruleCode) {
        if (ruleCode == null || ruleCode.isBlank()) {
            throw new ServiceException("计算规则编码不能为空");
        }
        return CalculationCacheConstants.RULE_KEY_PREFIX + ruleCode;
    }
}
