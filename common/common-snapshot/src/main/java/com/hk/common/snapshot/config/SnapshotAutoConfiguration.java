package com.hk.common.snapshot.config;

import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceAutoConfiguration;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.snapshot.SnapshotTemplate;
import com.hk.common.snapshot.support.AggregateMetadata;
import com.hk.common.snapshot.support.SnapshotRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 公共快照自动装配，不依赖或创建任何具体业务快照实体。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
@AutoConfiguration(after = DynamicDataSourceAutoConfiguration.class, afterName = {
        "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
        "org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration",
        "com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration"})
@ConditionalOnBean({DataSource.class, ObjectMapper.class})
@EnableConfigurationProperties(SnapshotProperties.class)
public class SnapshotAutoConfiguration {

    /**
     * 创建不继承请求线程变量的有界专用线程池，禁止调用线程执行回退。
     *
     * @param properties 存储并发参数
     * @return 应用关闭时停止接受新任务的专用池
     */
    @Bean(name = "snapshotExecutor", destroyMethod = "shutdown")
    @ConditionalOnMissingBean(name = "snapshotExecutor")
    public ThreadPoolExecutor snapshotExecutor(SnapshotProperties properties) {
        AtomicInteger sequence = new AtomicInteger();
        ThreadFactory factory = task -> new Thread(null, task,
                "snapshot-storage-" + sequence.incrementAndGet(), 0, false);
        return new ThreadPoolExecutor(properties.getThreads(), properties.getThreads(),
                60, TimeUnit.SECONDS, new ArrayBlockingQueue<>(properties.getQueueCapacity()),
                factory, new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * 延迟取得标准服务代理，避免注册表构造时提前实例化业务服务。
     *
     * @param services 容器标准服务
     * @return 快照目标注册表
     */
    @Bean
    @ConditionalOnMissingBean
    public SnapshotRegistry snapshotRegistry(ObjectProvider<IService<?>> services) {
        return new SnapshotRegistry(() -> services.orderedStream().toList());
    }

    /**
     * 创建本地整体类型的元数据缓存。
     *
     * @param registry 标准服务注册表
     * @return 整体元数据
     */
    @Bean
    @ConditionalOnMissingBean
    public AggregateMetadata aggregateMetadata(SnapshotRegistry registry) {
        return new AggregateMetadata(registry);
    }

    /**
     * 装配统一取数及异步快照入口。
     *
     * @param mapper 统一JSON转换器
     * @param metadata 本地整体元数据
     * @param executor 专用存储线程池
     * @param dataSource 当前服务数据源
     * @return 公共快照模板
     */
    @Bean
    @ConditionalOnMissingBean
    public SnapshotTemplate snapshotTemplate(ObjectMapper mapper, AggregateMetadata metadata,
                                              @Qualifier("snapshotExecutor") ThreadPoolExecutor executor,
                                              DataSource dataSource) {
        return new SnapshotTemplate(mapper, metadata, executor, dataSource);
    }

}
