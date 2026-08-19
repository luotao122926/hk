package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.ProductGroupSpecification;

import java.util.List;

/**
 * 产品组规格服务。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
public interface IProductGroupSpecificationService extends IService<ProductGroupSpecification> {

    /**
     * 根据条件查询产品组规格列表。
     *
     * @param productGroupSpecification 查询条件
     * @return 产品组规格列表
     */
    List<ProductGroupSpecification> selectProductGroupSpecificationList(
            ProductGroupSpecification productGroupSpecification);

    /**
     * 校验产品组规格是否唯一。
     *
     * @param productGroupSpecification 产品组规格
     * @return 唯一时返回 true
     */
    boolean checkSpecificationUnique(ProductGroupSpecification productGroupSpecification);

    /**
     * 校验并补全产品组信息。
     *
     * @param productGroupSpecification 产品组规格
     */
    void normalizeProductGroup(ProductGroupSpecification productGroupSpecification);

    /**
     * 批量删除产品组规格。
     *
     * @param ids 产品组规格标识数组
     * @return 删除的数据量
     */
    int deleteProductGroupSpecificationByIds(Long[] ids);
}
