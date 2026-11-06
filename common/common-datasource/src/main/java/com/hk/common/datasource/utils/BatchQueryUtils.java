package com.hk.common.datasource.utils;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.github.pagehelper.PageHelper;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.threadpool.CommonThreadPools;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * 非分页关联查询的集合汇总工具，小集合单次查询，大集合受控分片查询。
 *
 * @author hk
 * @date 2026-10-29 13:00:00
 */
public final class BatchQueryUtils {

    /**
     * 批量查询的最大工作线程数及单次查询的在途分片数。
     */
    private static final int QUERY_CONCURRENCY = 4;

    /**
     * 标识查询分片，包括共享池饱和时由调用线程执行的分片。
     */
    private static final ThreadLocal<Boolean> QUERY_WORKER = new ThreadLocal<>();

    /**
     * 禁止实例化查询工具。
     */
    private BatchQueryUtils() {
    }

    /**
     * 去重后查询并按分片顺序汇总，空集合不查库，不超过默认批大小只查询一次。
     * 大集合通过公共 IO 池并行查询，已在 IO 工作线程或查询分片内时同步执行，避免嵌套等待。
     * 工具不管理事务，异步分片不传递调用线程的事务上下文。
     * 回调只能执行当前分片的只读查询，不得写共享缓存；权限查询须在回调内建立自身作用域。
     *
     * @param keys  关联查询键集合
     * @param query 当前分片的查询，结果不能为 null，允许返回空集合
     * @param <K>   查询键类型
     * @param <V>   查询结果类型
     * @return 按分片顺序汇总的结果，未做结果去重
     */
    public static <K, V> List<V> query(Collection<K> keys, Function<List<K>, List<V>> query) {
        Objects.requireNonNull(keys, "关联查询键不能为空");
        Objects.requireNonNull(query, "关联查询方法不能为空");
        List<K> values = new ArrayList<>(new LinkedHashSet<>(keys));
        if (values.isEmpty()) {
            return List.of();
        }
        if (PageHelper.getLocalPage() != null) {
            throw new IllegalStateException("批量关联查询不能使用分页上下文");
        }
        if (values.size() <= BatchMapper.DEFAULT_BATCH_SIZE) {
            return Objects.requireNonNull(query.apply(values), "关联查询结果不能为空");
        }
        List<V> result = new ArrayList<>();
        if (CommonThreadPools.isIoThread() || Boolean.TRUE.equals(QUERY_WORKER.get())) {
            for (int offset = 0; offset < values.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
                List<K> batch = values.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, values.size()));
                result.addAll(Objects.requireNonNull(query.apply(batch), "关联查询结果不能为空"));
            }
            return result;
        }
        String dataSourceKey = DynamicDataSourceContextHolder.peek();
        Map<String, Object> securitySnapshot = new ConcurrentHashMap<>(SecurityContextHolder.getLocalMap());
        int windowSize = BatchMapper.DEFAULT_BATCH_SIZE * QUERY_CONCURRENCY;
        for (int window = 0; window < values.size(); window += windowSize) {
            List<CompletableFuture<List<V>>> futures = new ArrayList<>();
            for (int offset = window; offset < Math.min(window + windowSize, values.size());
                 offset += BatchMapper.DEFAULT_BATCH_SIZE) {
                List<K> batch = List.copyOf(values.subList(offset,
                        Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, values.size())));
                futures.add(CompletableFuture.supplyAsync(() -> {
                    Map<String, Object> previousSecurity = SecurityContextHolder.getLocalMap();
                    Boolean previousWorker = QUERY_WORKER.get();
                    DynamicDataSourceContextHolder.push(dataSourceKey);
                    try {
                        QUERY_WORKER.set(true);
                        SecurityContextHolder.setLocalMap(new ConcurrentHashMap<>(securitySnapshot));
                        return Objects.requireNonNull(query.apply(batch), "关联查询结果不能为空");
                    } finally {
                        PageHelper.clearPage();
                        SecurityContextHolder.setLocalMap(previousSecurity);
                        DynamicDataSourceContextHolder.poll();
                        if (previousWorker == null) {
                            QUERY_WORKER.remove();
                        } else {
                            QUERY_WORKER.set(previousWorker);
                        }
                    }
                }, CommonThreadPools.ioExecutor()));
            }
            try {
                CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
            } catch (CompletionException exception) {
                if (exception.getCause() instanceof RuntimeException cause) {
                    throw cause;
                }
                if (exception.getCause() instanceof Error cause) {
                    throw cause;
                }
                throw exception;
            }
            for (CompletableFuture<List<V>> future : futures) {
                result.addAll(future.join());
            }
        }
        return result;
    }
}
