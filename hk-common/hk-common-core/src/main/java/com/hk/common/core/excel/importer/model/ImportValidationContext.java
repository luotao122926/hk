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

    /**
     * 当前导入行号。
     */
    private final int rowNum;

    /**
     * 是否支持更新已有数据。
     */
    private final boolean updateSupport;

    /**
     * 操作人员账号。
     */
    private final String operName;

    /**
     * 当前批次导入数据。
     */
    private final List<T> dataList;

    /**
     * 导入校验共享属性。
     */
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
