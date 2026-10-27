package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.dto.ProductGroupDTO;
import com.hk.basicdata.domain.vo.ProductGroupVO;

import java.util.List;

/**
 * 产品组信息服务。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
public interface IProductGroupService extends IService<ProductGroup> {

    /**
     * 根据条件查询产品组列表。
     *
     * @param query 查询条件
     * @return 产品组信息列表
     */
    List<ProductGroupVO> selectProductGroupList(ProductGroupDTO query);

    /**
     * 查询全部可选产品组。
     *
     * @return 产品组信息列表
     */
    List<ProductGroupVO> selectProductGroupOptions();

    /**
     * 仅根据产品组代码校验唯一性，不排除当前记录。
     *
     * @param productGroupCode 产品组代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkProductGroupCodeUnique(String productGroupCode);

    /**
     * 批量删除产品组信息。
     *
     * @param ids 产品组标识数组
     * @return 删除的数据量
     */
    int deleteProductGroupByIds(Long[] ids);
}
