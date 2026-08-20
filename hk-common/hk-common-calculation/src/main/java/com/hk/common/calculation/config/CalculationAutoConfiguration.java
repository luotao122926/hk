package com.hk.common.calculation.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.common.calculation.cache.CalculationRuleRedisCache;
import com.hk.common.calculation.service.CalculationExpressionExecutor;
import com.hk.common.calculation.service.CalculationRuleEngine;
import com.hk.common.redis.service.RedisService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 公共计算规则自动配置。
 *
 * @author hk
 * @date 2026-08-19 17:00:00
 */
@AutoConfiguration
public class CalculationAutoConfiguration {

    /**
     * 创建计算规则 Redis 缓存访问器。
     *
     * @param redisService Redis 公共服务
     * @param objectMapper JSON 对象转换器
     * @return 计算规则 Redis 缓存访问器
     */
    @Bean
    @ConditionalOnMissingBean
    public CalculationRuleRedisCache calculationRuleRedisCache(RedisService redisService,
                                                                ObjectMapper objectMapper) {
        return new CalculationRuleRedisCache(redisService, objectMapper);
    }

    /**
     * 创建公共计算规则引擎。
     *
     * @param ruleCache 计算规则 Redis 缓存访问器
     * @return 公共计算规则引擎
     */
    @Bean
    @ConditionalOnMissingBean
    public CalculationRuleEngine calculationRuleEngine(CalculationRuleRedisCache ruleCache) {
        return new CalculationRuleEngine(ruleCache);
    }

    /**
     * 创建公共计算表达式执行器。
     *
     * @param calculationRuleEngine 公共计算规则引擎
     * @return 公共计算表达式执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public CalculationExpressionExecutor calculationExpressionExecutor(
            CalculationRuleEngine calculationRuleEngine) {
        return new CalculationExpressionExecutor(calculationRuleEngine);
    }
}
