package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.ProductFamily;
import com.hk.basicdata.material.domain.dto.ProductFamilyDTO;
import com.hk.basicdata.material.domain.vo.ProductFamilyVO;

import java.util.List;

/**
 * 产品组信息服务。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
public interface IProductFamilyService extends IService<ProductFamily> {

    /**
     * 根据条件查询产品组列表。
     *
     * @param query 查询条件
     * @return 产品组信息列表
     */
    List<ProductFamilyVO> selectProductFamilyList(ProductFamilyDTO query);

    /**
     * 查询全部可选产品组。
     *
     * @return 产品组信息列表
     */
    List<ProductFamilyVO> selectProductFamilyOptions();

    /**
     * 仅根据产品组编码校验唯一性，不排除当前记录。
     *
     * @param productFamilyCode 产品组编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkProductFamilyCodeUnique(String productFamilyCode);

    /**
     * 批量删除产品组信息。
     *
     * @param ids 产品组标识数组
     * @return 删除的数据量
     */
    int deleteProductFamilyByIds(Long[] ids);
}
