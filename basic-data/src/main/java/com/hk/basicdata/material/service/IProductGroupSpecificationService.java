package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.ProductGroupSpecification;
import com.hk.basicdata.material.domain.dto.ProductGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ProductGroupSpecificationVO;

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
     * @param query 查询条件
     * @return 产品组规格列表
     */
    List<ProductGroupSpecificationVO> selectProductGroupSpecificationList(
            ProductGroupSpecificationDTO query);

    /**
     * 仅根据产品组标识、规格校验唯一性，不排除当前记录。
     *
     * @param productGroupId 产品组标识
     * @param specification  规格
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkSpecificationUnique(Long productGroupId, String specification);

    /**
     * 校验并补全产品组信息。
     *
     * @param productGroupSpecification 产品组规格
     */
    void normalizeProductFamily(ProductGroupSpecification productGroupSpecification);

    /**
     * 批量删除产品组规格。
     *
     * @param ids 产品组规格标识数组
     * @return 删除的数据量
     */
    int deleteProductGroupSpecificationByIds(Long[] ids);
}
