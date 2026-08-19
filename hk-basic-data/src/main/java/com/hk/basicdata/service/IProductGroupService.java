package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.ProductGroup;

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
     * @param productGroup 查询条件
     * @return 产品组信息列表
     */
    List<ProductGroup> selectProductGroupList(ProductGroup productGroup);

    /**
     * 查询全部可选产品组。
     *
     * @return 产品组信息列表
     */
    List<ProductGroup> selectProductGroupOptions();

    /**
     * 校验产品组代码是否唯一。
     *
     * @param productGroup 产品组信息
     * @return 唯一时返回 true
     */
    boolean checkProductGroupCodeUnique(ProductGroup productGroup);

    /**
     * 批量删除产品组信息。
     *
     * @param ids 产品组标识数组
     * @return 删除的数据量
     */
    int deleteProductGroupByIds(Long[] ids);
}
