package com.hk.common.datasource.domain;

import java.util.List;

/**
 * 动态数据源批量刷新结果。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
public class DynamicDataSourceRefreshResult {
    /**
     * 待加载配置总数。
     */
    private final int totalCount;
    /**
     * 加载成功数量。
     */
    private final int successCount;
    /**
     * 加载失败数量。
     */
    private final int failureCount;
    /**
     * 当前成功加载的数据源键。
     */
    private final List<String> loadedKeys;
    /**
     * 加载失败信息。
     */
    private final List<String> failureMessages;

    /**
     * 创建动态数据源批量刷新结果。
     *
     * @param totalCount 待加载配置总数
     * @param successCount 加载成功数量
     * @param failureCount 加载失败数量
     * @param loadedKeys 当前成功加载的数据源键
     * @param failureMessages 加载失败信息
     */
    public DynamicDataSourceRefreshResult(int totalCount, int successCount, int failureCount,
                                          List<String> loadedKeys, List<String> failureMessages) {
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.loadedKeys = List.copyOf(loadedKeys);
        this.failureMessages = List.copyOf(failureMessages);
    }

    /**
     * 获取待加载配置总数。
     *
     * @return 待加载配置总数
     */
    public int getTotalCount() {
        return totalCount;
    }

    /**
     * 获取加载成功数量。
     *
     * @return 加载成功数量
     */
    public int getSuccessCount() {
        return successCount;
    }

    /**
     * 获取加载失败数量。
     *
     * @return 加载失败数量
     */
    public int getFailureCount() {
        return failureCount;
    }

    /**
     * 获取当前成功加载的数据源键。
     *
     * @return 当前成功加载的数据源键
     */
    public List<String> getLoadedKeys() {
        return loadedKeys;
    }

    /**
     * 获取加载失败信息。
     *
     * @return 加载失败信息
     */
    public List<String> getFailureMessages() {
        return failureMessages;
    }
}
