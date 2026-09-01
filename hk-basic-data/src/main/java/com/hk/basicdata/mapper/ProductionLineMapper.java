package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.ProductionLine;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 浜х嚎淇℃伅鏁版嵁璁块棶鎺ュ彛銆? *
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
public interface ProductionLineMapper extends BatchMapper<ProductionLine> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ浜х嚎鍒楄〃銆?     *
     *
     * @param productionLine 鏌ヨ鏉′欢
     * @return 浜х嚎淇℃伅鍒楄〃
     */
    List<ProductionLine> selectProductionLineList(ProductionLine productionLine);

    /**
     * 鏍规嵁浜х嚎缂栫爜鏌ヨ浜х嚎淇℃伅銆?     *
     *
     * @param lineCode 浜х嚎缂栫爜
     * @return 浜х嚎淇℃伅锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    ProductionLine selectByLineCode(String lineCode);
}
