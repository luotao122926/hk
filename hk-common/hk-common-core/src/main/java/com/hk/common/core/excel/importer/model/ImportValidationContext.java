package com.hk.common.core.excel.importer.model;

import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 逐行导入校验上下文，直接持有本批次强类型数据，不进行属性字典二次存储。
 *
 * @param <T>            导入实体类型
 * @param <D>            业务定义的批次校验数据类型
 * @param rowNum         当前导入行号。
 * @param updateSupport  是否支持更新已有数据。
 * @param operName       操作人员账号。
 * @param dataList       当前批次导入数据。
 * @param validationData 本批次独享的强类型关联数据和已有记录。
 * @author hk
 * @date 2026-10-29 12:00:00
 */
public record ImportValidationContext<T, D extends ValidationData<?, ?, ?, ?>>(int rowNum, boolean updateSupport,
                                                                               String operName, List<T> dataList,
                                                                               D validationData) {

    /**
     * 创建行级上下文，同一批次的各行直接引用同一个批次数据对象。
     *
     * @param rowNum         当前行号
     * @param updateSupport  是否支持更新
     * @param operName       操作人
     * @param dataList       本批次导入实体
     * @param validationData 本批次独享的校验数据
     */
    public ImportValidationContext(int rowNum, boolean updateSupport, String operName, List<T> dataList,
                                   D validationData) {
        this.rowNum = rowNum;
        this.updateSupport = updateSupport;
        this.operName = operName;
        this.dataList = dataList;
        this.validationData = Objects.requireNonNull(validationData, "导入校验数据不能为空");
    }

    /**
     * 获取当前行号。
     *
     * @return 当前行号
     */
    @Override
    public int rowNum() {
        return rowNum;
    }

    /**
     * 获取更新开关。
     *
     * @return 是否支持更新
     */
    @Override
    public boolean updateSupport() {
        return updateSupport;
    }

    /**
     * 获取操作人。
     *
     * @return 操作人账号
     */
    @Override
    public String operName() {
        return operName;
    }

    /**
     * 获取本批次导入实体。
     *
     * @return 导入实体集合
     */
    @Override
    public List<T> dataList() {
        return dataList;
    }

    /**
     * 直接获取业务定义的批次校验数据。
     *
     * @return 强类型批次校验数据
     */
    @Override
    public D validationData() {
        return validationData;
    }

    /**
     * 获取本批次指定业务键的重复行索引，不跨导入共享状态。
     *
     * @param key 唯一性规则标识
     * @return 校验值与首次出现行号的索引
     */
    public Map<Object, Integer> getUniqueCache(String key) {
        return validationData.getUniqueCache(key);
    }

}
