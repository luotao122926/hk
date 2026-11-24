package com.hk.common.redis.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.BaseConfig;
import org.redisson.config.Config;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.context.annotation.Lazy;
import com.hk.common.redis.utils.RedissonUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.connection.RedisConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

/**
 * 复用现有 Redis 连接配置接入 Redisson 分布式锁，由组件管理锁生命周期。
 *
 * @author hk
 * @date 2026-11-24 12:00:00
 */
@AutoConfiguration(after = DataRedisAutoConfiguration.class)
public class RedissonConfig {

    /**
     * 适配单机、哨兵及集群 Redis，不引入另一套地址或密码配置。
     *
     * @param connectionFactory 已配置的 Redis 连接工厂
     * @return 分布式锁客户端
     */
    @Lazy
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnMissingBean(RedissonClient.class)
    public RedissonClient redissonClient(RedisConnectionFactory connectionFactory) {
        if (!(connectionFactory instanceof LettuceConnectionFactory lettuce)) {
            throw new IllegalStateException("Redisson 公共客户端需要 Lettuce 连接工厂或已有 RedissonClient");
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
     * 注册公共工具入口，延迟获取客户端，允许业务提供自己的客户端实例。
     *
     * @param clients 客户端提供器
     * @return Redisson 公共工具
     */
    @Bean
    @ConditionalOnMissingBean(RedissonUtils.class)
    public RedissonUtils redissonUtils(ObjectProvider<RedissonClient> clients) {
        return new RedissonUtils(clients);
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
