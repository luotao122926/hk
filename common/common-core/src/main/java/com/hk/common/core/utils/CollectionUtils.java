package com.hk.common.core.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 集合处理工具。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class CollectionUtils {

    /**
     * 禁止实例化工具类。
     */
    private CollectionUtils() {
    }

    /**
     * 将列表按指定大小拆分为多个视图列表。
     *
     * @param list      待拆分列表
     * @param batchSize 每批最大数量
     * @param <E>       元素类型
     * @return 拆分后的列表；参数无效时返回空列表
     */
    public static <E> List<List<E>> split(List<E> list, int batchSize) {
        if (list == null || list.isEmpty() || batchSize <= 0) {
            return Collections.emptyList();
        }
        List<List<E>> result = new ArrayList<>();
        for (int start = 0; start < list.size(); start += batchSize) {
            result.add(list.subList(start, Math.min(start + batchSize, list.size())));
        }
        return result;
    }
}
