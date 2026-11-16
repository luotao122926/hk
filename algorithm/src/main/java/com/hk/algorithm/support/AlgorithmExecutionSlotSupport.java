package com.hk.algorithm.support;

import com.hk.common.redis.service.RedisService;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 使用 Redis Lua 原子管理算法执行并发槽位。
 *
 * @author hk
 * @date 2026-07-29 16:03:31
 */
@Component
public class AlgorithmExecutionSlotSupport {

    /**
     * 算法执行槽位集合键。
     */
    private static final String SLOT_KEY = "hk:algorithm:{execution-slot}:active";

    /**
     * Redis槽位占领成功编码。
     */
    private static final long ACQUIRED = 1L;

    /**
     * 原子判断容量并占领算法执行槽位的 Lua 脚本。
     */
    private static final DefaultRedisScript<Long> ACQUIRE_SCRIPT = new DefaultRedisScript<>("""
            if redis.call('SISMEMBER', KEYS[1], ARGV[1]) == 1 then
                return 0
            end
            if redis.call('SCARD', KEYS[1]) >= tonumber(ARGV[2]) then
                return 0
            end
            redis.call('SADD', KEYS[1], ARGV[1])
            return 1
            """, Long.class);

    /**
     * 幂等释放算法执行槽位的 Lua 脚本。
     */
    private static final DefaultRedisScript<Long> RELEASE_SCRIPT = new DefaultRedisScript<>("""
            return redis.call('SREM', KEYS[1], ARGV[1])
            """, Long.class);

    /**
     * Redis公共服务。
     */
    private final RedisService redisService;

    /**
     * 创建算法执行槽位工具。
     *
     * @param redisService Redis公共服务
     */
    public AlgorithmExecutionSlotSupport(RedisService redisService) {
        this.redisService = redisService;
    }

    /**
     * 在并发上限内原子占领当前算法执行槽位。
     *
     * @param executionId   执行日志主键
     * @param workerId      执行节点标识
     * @param maxConcurrent 最大算法并发数
     * @return 是否成功占领槽位
     */
    public boolean tryAcquire(Long executionId, String workerId, int maxConcurrent) {
        if (executionId == null || workerId == null || workerId.isBlank()) {
            throw new IllegalArgumentException("算法执行标识和执行节点不能为空");
        }
        if (maxConcurrent < 1) {
            throw new IllegalArgumentException("算法最大并发数必须大于零");
        }
        Long result = redisService.executeLua(ACQUIRE_SCRIPT, List.of(SLOT_KEY),
                member(executionId, workerId), maxConcurrent);
        return result != null && result == ACQUIRED;
    }

    /**
     * 幂等释放当前算法执行槽位，槽位键不存在时按已经释放处理。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     */
    public void release(Long executionId, String workerId) {
        if (executionId == null || workerId == null || workerId.isBlank()) {
            return;
        }
        redisService.executeLua(RELEASE_SCRIPT, List.of(SLOT_KEY), member(executionId, workerId));
    }

    /**
     * 生成算法执行槽位成员标识。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     * @return Redis槽位成员标识
     */
    private String member(Long executionId, String workerId) {
        return executionId + ":" + workerId;
    }
}
