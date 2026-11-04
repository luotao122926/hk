package com.hk.basicdata.organization.mapper;

import com.hk.basicdata.organization.domain.ProductionLine;
import com.hk.basicdata.organization.domain.dto.ProductionLineDTO;
import com.hk.basicdata.organization.domain.vo.ProductionLineVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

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
     * @param query 查询条件
     * @return 浜х嚎淇℃伅鍒楄〃
     */
    List<ProductionLineVO> selectProductionLineList(ProductionLineDTO query);

    /**
     * 根据产线编码和组织编码查询产线信息。
     *
     * @param lineCode 产线编码
     * @param orgCode  组织编码
     * @return 产线信息，不存在时返回空
     */
    ProductionLineVO selectByLineAndOrg(@Param("lineCode") String lineCode,
                                        @Param("orgCode") String orgCode);
}
