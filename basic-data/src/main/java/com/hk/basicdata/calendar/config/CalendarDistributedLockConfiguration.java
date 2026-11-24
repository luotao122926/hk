package com.hk.basicdata.calendar.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.BaseConfig;
import org.redisson.config.Config;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

/**
 * 复用现有 Redis 连接配置接入 Redisson 分布式锁，由组件管理锁生命周期。
 *
 * @author hk
 * @date 2026-11-19 16:00:00
 */
@Configuration(proxyBeanMethods = false)
public class CalendarDistributedLockConfiguration {

    /**
     * 适配单机、哨兵及集群 Redis，不引入另一套地址或密码配置。
     *
     * @param connectionFactory 已配置的 Redis 连接工厂
     * @return 分布式锁客户端
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnMissingBean(RedissonClient.class)
    public RedissonClient calendarRedissonClient(RedisConnectionFactory connectionFactory) {
        if (!(connectionFactory instanceof LettuceConnectionFactory lettuce)) {
            throw new IllegalStateException("日历分布式锁需要 Lettuce 连接工厂或已有 RedissonClient");
        }
        Config config = new Config();
        config.setCodec(StringCodec.INSTANCE);
        config.setThreads(2);
        config.setNettyThreads(2);
        boolean ssl = lettuce.getClientConfiguration().isUseSsl();
        var sentinel = lettuce.getSentinelConfiguration();
        var cluster = lettuce.getClusterConfiguration();
        if (sentinel != null) {
            var servers = config.useSentinelServers().setMasterName(sentinel.getMaster().getName())
                    .setDatabase(sentinel.getDatabase());
            sentinel.getSentinels().forEach(node -> servers.addSentinelAddress(address(ssl, node.getHost(), node.getPort())));
            servers.setSentinelUsername(sentinel.getSentinelUsername());
            if (sentinel.getSentinelPassword().isPresent()) {
                servers.setSentinelPassword(new String(sentinel.getSentinelPassword().get()));
            }
            configureAuthentication(servers, sentinel);
        } else if (cluster != null) {
            var servers = config.useClusterServers();
            cluster.getClusterNodes().forEach(node -> servers.addNodeAddress(address(ssl, node.getHost(), node.getPort())));
            configureAuthentication(servers, cluster);
        } else {
            var standalone = lettuce.getStandaloneConfiguration();
            var servers = config.useSingleServer()
                    .setAddress(address(ssl, standalone.getHostName(), standalone.getPort()))
                    .setDatabase(standalone.getDatabase());
            configureAuthentication(servers, standalone);
        }
        return Redisson.create(config);
    }

    /**
     * 复制数据节点的认证信息，不在日志输出凭据。
     *
     * @param target Redisson 节点配置
     * @param source 现有节点配置
     */
    private void configureAuthentication(BaseConfig<?> target, RedisConfiguration.WithAuthentication source) {
        target.setUsername(source.getUsername());
        if (source.getPassword().isPresent()) {
            target.setPassword(new String(source.getPassword().get()));
        }
    }

    /**
     * 创建支持 TLS 和 IPv6 的节点地址。
     *
     * @param ssl 是否使用 TLS
     * @param host 节点主机
     * @param port 节点端口
     * @return Redisson 节点地址
     */
    private String address(boolean ssl, String host, int port) {
        String authority = host.contains(":") && !host.startsWith("[") ? "[" + host + "]" : host;
        return (ssl ? "rediss://" : "redis://") + authority + ":" + port;
    }
}
