package com.hk.common.core.excel.importer.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 导入校验上下文
 *
 * @param <T> 数据类型
 */
public class ImportValidationContext<T> {

    private final int rowNum;

    private final boolean updateSupport;

    private final String operName;

    private final List<T> dataList;

    private final Map<String, Object> attributes;

    public ImportValidationContext(int rowNum, boolean updateSupport, String operName, List<T> dataList,
                                   Map<String, Object> attributes) {
        this.rowNum = rowNum;
        this.updateSupport = updateSupport;
        this.operName = operName;
        this.dataList = dataList;
        this.attributes = attributes == null ? new HashMap<>() : attributes;
    }

    public int getRowNum() {
        return rowNum;
    }

    public boolean isUpdateSupport() {
        return updateSupport;
    }

    public String getOperName() {
        return operName;
    }

    public List<T> getDataList() {
        return dataList;
    }

    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public Map<Object, Integer> getUniqueCache(String key) {
        Object value = attributes.get(key);
        if (value instanceof Map<?, ?> cache) {
            return (Map<Object, Integer>) cache;
        }
        Map<Object, Integer> cache = new HashMap<>();
        attributes.put(key, cache);
        return cache;
    }
}
