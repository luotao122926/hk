package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.ProductionLine;
import com.hk.basicdata.domain.dto.ProductionLineDTO;
import com.hk.basicdata.domain.vo.ProductionLineVO;

import java.util.List;

/**
 * 产线信息服务。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
public interface IProductionLineService extends IService<ProductionLine> {

    /**
     * 根据条件查询产线列表。
     *
     * @param query 查询条件
     * @return 产线信息列表
     */
    List<ProductionLineVO> selectProductionLineList(ProductionLineDTO query);

    /**
     * 校验产线编码是否唯一。
     *
     * @param dto 产线信息
     * @return 唯一时返回 true
     */
    boolean checkLineCodeUnique(ProductionLineDTO dto);

    /**
     * 批量删除产线信息。
     *
     * @param ids 产线标识数组
     * @return 删除的数据量
     */
    int deleteProductionLineByIds(Long[] ids);
}
