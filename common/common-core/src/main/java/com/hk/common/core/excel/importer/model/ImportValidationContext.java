package com.hk.common.core.excel.importer.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 逐行导入校验上下文，各缓存直接保存业务指定类型，同批次各行共享且批次之间独立。
 *
 * @param <T> 导入实体类型
 * @author hk
 * @date 2026-10-29 18:00:00
 */
public class ImportValidationContext<T> {

    /**
     * 默认主要关联缓存名称。
     */
    public static final String SOURCES = "sources";

    /**
     * 默认已有记录缓存名称。
     */
    public static final String EXISTING = "existing";

    /**
     * 默认补充关联缓存名称。
     */
    public static final String REFERENCES = "references";

    /**
     * 当前导入行号。
     */
    private final int rowNum;

    /**
     * 是否支持更新已有记录。
     */
    private final boolean updateSupport;

    /**
     * 当前操作人员。
     */
    private final String operName;

    /**
     * 当前批次导入实体。
     */
    private final List<T> dataList;

    /**
     * 按业务名称区分的对象或主键缓存，每份缓存直接保存原始值。
     */
    private final Map<String, Map<String, ?>> caches;

    /**
     * 各对象缓存首次绑定的数据类型，同批次所有行共享。
     */
    private final Map<String, Class<?>> cacheTypes;

    /**
     * 各唯一性规则对应的首次出现行号。
     */
    private final Map<String, Map<Object, Integer>> uniqueCaches;

    /**
     * 当前批次允许使用的字典值。
     */
    private Set<String> dictionaryValues;

    /**
     * 创建独享缓存的批次上下文。
     *
     * @param rowNum 当前行号
     * @param updateSupport 是否支持更新
     * @param operName 操作人员
     * @param dataList 当前批次导入实体
     */
    public ImportValidationContext(int rowNum, boolean updateSupport, String operName, List<T> dataList) {
        this.rowNum = rowNum;
        this.updateSupport = updateSupport;
        this.operName = operName;
        this.dataList = dataList;
        this.caches = new ConcurrentHashMap<>();
        this.cacheTypes = new ConcurrentHashMap<>();
        this.uniqueCaches = new HashMap<>();
        this.dictionaryValues = Set.of();
    }

    /**
     * 创建共享同一批次缓存的行级上下文。
     *
     * @param rowNum 当前行号
     * @param updateSupport 是否支持更新
     * @param operName 操作人员
     * @param dataList 当前批次导入实体
     * @param batch 当前批次上下文
     */
    public ImportValidationContext(int rowNum, boolean updateSupport, String operName, List<T> dataList,
                                   ImportValidationContext<T> batch) {
        this.rowNum = rowNum;
        this.updateSupport = updateSupport;
        this.operName = operName;
        this.dataList = dataList;
        this.caches = batch.caches;
        this.cacheTypes = batch.cacheTypes;
        this.uniqueCaches = batch.uniqueCaches;
        this.dictionaryValues = batch.dictionaryValues;
    }

    /**
     * 获取当前导入行号。
     *
     * @return 行号
     */
    public int rowNum() {
        return rowNum;
    }

    /**
     * 获取更新开关。
     *
     * @return 是否支持更新
     */
    public boolean updateSupport() {
        return updateSupport;
    }

    /**
     * 获取当前操作人员。
     *
     * @return 操作人员
     */
    public String operName() {
        return operName;
    }

    /**
     * 获取当前导入批次。
     *
     * @return 导入实体集合
     */
    public List<T> dataList() {
        return dataList;
    }

    /**
     * 设置当前批次允许使用的字典值。
     *
     * @param values 字典值集合
     */
    public void setDictionaryValues(Set<String> values) {
        dictionaryValues = Set.copyOf(values);
    }

    /**
     * 获取当前批次指定规则的重复行索引。
     *
     * @param key 唯一性规则标识
     * @return 校验值与首次出现行号的索引
     */
    public Map<Object, Integer> getUniqueCache(String key) {
        return uniqueCaches.computeIfAbsent(key, ignored -> new HashMap<>());
    }

    /**
     * 按业务名称获取对象缓存，不同用途或不同类型的关联数据使用不同名称。
     *
     * @param name 缓存名称，可使用公共名称，也可由业务定义多个关联缓存名称
     * @param type 缓存值类型，仅保存主键时传入 String.class
     * @param <V> 缓存值类型
     * @return 本批次指定名称的缓存，不复制或转换原始对象
     * @throws IllegalArgumentException 名称为空或同名缓存已绑定其他类型时抛出
     */
    public <V> Map<String, V> getCache(String name, Class<V> type) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("导入缓存名称不能为空");
        }
        Objects.requireNonNull(type, "导入缓存类型不能为空");
        Class<?> boundType = cacheTypes.putIfAbsent(name, type);
        if (boundType != null && boundType != type) {
            throw new IllegalArgumentException("导入缓存类型不一致：" + name
                    + "，已绑定：" + boundType.getName() + "，本次请求：" + type.getName());
        }
        Map<String, ?> cache = caches.computeIfAbsent(name, ignored -> new HashMap<>());
        return (Map<String, V>) cache;
    }

    /**
     * 获取当前批次字典值缓存。
     *
     * @return 当前批次字典值缓存
     */
    public Set<String> getDictionaryValues() {
        return dictionaryValues;
    }
}
