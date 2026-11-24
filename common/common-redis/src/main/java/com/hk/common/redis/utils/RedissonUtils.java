package com.hk.common.redis.utils;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.util.Assert;

/**
 * 公共 Redisson 工具，统一使用容器管理的客户端，不自行维护锁租期或续期线程。
 *
 * @author hk
 * @date 2026-11-24 12:00:00
 */
public class RedissonUtils {

    private final ObjectProvider<RedissonClient> clients;

    /**
     * 延迟获取公共客户端，未使用 Redisson 的服务不主动建立额外连接。
     *
     * @param clients 容器客户端提供器
     */
    public RedissonUtils(ObjectProvider<RedissonClient> clients) {
        this.clients = clients;
    }

    /**
     * 获取容器管理的共享客户端，调用方不得自行关闭。
     *
     * @return 共享客户端
     */
    public RedissonClient getClient() {
        return clients.getObject();
    }

    /**
     * 获取指定名称的分布式锁，释放锁必须由持锁线程执行。
     *
     * @param name 锁名称
     * @return 分布式锁
     */
    public RLock getLock(String name) {
        Assert.hasText(name, "分布式锁名称不能为空");
        return getClient().getLock(name);
    }

    /**
     * 判断指定锁是否已被任意线程持有，此判断不能代替原子加锁。
     *
     * @param name 锁名称
     * @return 是否已加锁
     */
    public boolean isLocked(String name) {
        return getLock(name).isLocked();
    }
}
