package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.ProductionLine;

import java.util.List;

/**
 * 产线信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
public interface ProductionLineMapper extends BaseMapper<ProductionLine> {

    /**
     * 根据条件查询产线列表。
     *
     * @param productionLine 查询条件
     * @return 产线信息列表
     */
    List<ProductionLine> selectProductionLineList(ProductionLine productionLine);

    /**
     * 根据产线编码查询产线信息。
     *
     * @param lineCode 产线编码
     * @return 产线信息，不存在时返回空
     */
    ProductionLine selectByLineCode(String lineCode);
}
