package com.hk.common.core.excel.importer.model;

import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 逐行导入校验上下文，同批次共享独立的校验数据。
 *
 * @param <T> 导入实体类型
 * @param rowNum 当前导入行号
 * @param updateSupport 是否支持更新已有数据
 * @param operName 操作人员账号
 * @param dataList 当前批次导入数据
 * @param validationData 本批次独享的关联数据和已有记录
 * @author hk
 * @date 2026-10-29 16:00:00
 */
public record ImportValidationContext<T>(int rowNum, boolean updateSupport, String operName,
                                         List<T> dataList, ValidationData validationData) {

    /**
     * 创建行级上下文，同一批次各行引用同一校验数据对象。
     *
     * @param rowNum 当前行号
     * @param updateSupport 是否支持更新
     * @param operName 操作人
     * @param dataList 本批次导入实体
     * @param validationData 本批次独享的校验数据
     */
    public ImportValidationContext {
        Objects.requireNonNull(validationData, "导入校验数据不能为空");
    }

    /**
     * 获取本批次指定规则的重复行索引，不跨导入共享状态。
     *
     * @param key 唯一性规则标识
     * @return 校验值与首次出现行号的索引
     */
    public Map<Object, Integer> getUniqueCache(String key) {
        return validationData.getUniqueCache(key);
    }
}
