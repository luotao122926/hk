package com.hk.job.admin.scheduler.route;

import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteBusyover;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteConsistentHash;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteFailover;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteFirst;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteLFU;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteLRU;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteLast;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteRandom;
import com.hk.job.admin.scheduler.route.strategy.ExecutorRouteRound;

import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.job.admin.scheduler.route.strategy.*;
import com.hk.job.admin.util.I18nUtil;

/**
 * 执行器路由策略枚举。
 *
 * @author hk
 * @date 2026-09-17 17:18:50
 */
public enum ExecutorRouteStrategyEnum implements BaseCodeEnum {

    /**
     * 第一个地址。
     */
    FIRST("jobconf_route_first", new ExecutorRouteFirst()),

    /**
     * 最后一个地址。
     */
    LAST("jobconf_route_last", new ExecutorRouteLast()),

    /**
     * 轮询地址。
     */
    ROUND("jobconf_route_round", new ExecutorRouteRound()),

    /**
     * 随机地址。
     */
    RANDOM("jobconf_route_random", new ExecutorRouteRandom()),

    /**
     * 一致性哈希地址。
     */
    CONSISTENT_HASH("jobconf_route_consistenthash", new ExecutorRouteConsistentHash()),

    /**
     * 最不经常使用地址。
     */
    LEAST_FREQUENTLY_USED("jobconf_route_lfu", new ExecutorRouteLFU()),

    /**
     * 最近最久未使用地址。
     */
    LEAST_RECENTLY_USED("jobconf_route_lru", new ExecutorRouteLRU()),

    /**
     * 故障转移地址。
     */
    FAILOVER("jobconf_route_failover", new ExecutorRouteFailover()),

    /**
     * 忙碌转移地址。
     */
    BUSYOVER("jobconf_route_busyover", new ExecutorRouteBusyover()),

    /**
     * 分片广播地址。
     */
    SHARDING_BROADCAST("jobconf_route_shard", null);

    /**
     * 国际化资源键。
     */
    private final String titleKey;

    /**
     * 路由实现。
     */
    private final ExecutorRouter router;

    /**
     * 创建执行器路由策略。
     *
     * @param titleKey 国际化资源键
     * @param router   路由实现
     */
    ExecutorRouteStrategyEnum(String titleKey, ExecutorRouter router) {
        this.titleKey = titleKey;
        this.router = router;
    }

    /**
     * 根据编码匹配路由策略。
     *
     * @param name        路由策略编码
     * @param defaultItem 默认路由策略
     * @return 匹配的路由策略
     */
    public static ExecutorRouteStrategyEnum match(String name, ExecutorRouteStrategyEnum defaultItem) {
        if (name != null) {
            for (ExecutorRouteStrategyEnum item : ExecutorRouteStrategyEnum.values()) {
                if (item.name().equals(name)) {
                    return item;
                }
            }
        }
        return defaultItem;
    }

    /**
     * 获取路由策略显示名称。
     *
     * @return 路由策略显示名称
     */
    public String getTitle() {
        String title = I18nUtil.getString(titleKey);
        return title == null ? name() : title;
    }

    /**
     * 获取路由实现。
     *
     * @return 路由实现，分片广播策略无单地址路由实现
     */
    public ExecutorRouter getRouter() {
        return router;
    }

    /**
     * 获取路由策略编码。
     *
     * @return 路由策略编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取路由策略显示名称。
     *
     * @return 路由策略显示名称
     */
    @Override
    public String getValue() {
        return getTitle();
    }

    /**
     * 获取枚举值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return "String";
    }

}
