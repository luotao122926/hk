package com.hk.basicdata.organization.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.organization.domain.ProductionLine;
import com.hk.basicdata.organization.domain.dto.ProductionLineDTO;
import com.hk.basicdata.organization.domain.vo.ProductionLineVO;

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
     * 仅根据产线代码、组织代码校验唯一性，不排除当前记录。
     *
     * @param lineCode 产线代码
     * @param orgCode  组织代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkLineCodeUnique(String lineCode, String orgCode);

    /**
     * 批量删除产线信息。
     *
     * @param ids 产线标识数组
     * @return 删除的数据量
     */
    int deleteProductionLineByIds(Long[] ids);
}
