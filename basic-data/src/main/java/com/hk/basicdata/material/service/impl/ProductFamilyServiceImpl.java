package com.hk.basicdata.material.service.impl;

import com.hk.basicdata.material.domain.ProductFamily;
import com.hk.basicdata.material.domain.dto.ProductFamilyDTO;
import com.hk.basicdata.material.domain.vo.ProductFamilyVO;
import com.hk.basicdata.material.mapper.ProductFamilyMapper;
import com.hk.basicdata.material.service.IProductFamilyService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 产品组信息服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Service
public class ProductFamilyServiceImpl extends BaseServiceImpl<ProductFamilyMapper, ProductFamily, ProductFamilyVO>
        implements IProductFamilyService {

    @Resource
    private ProductFamilyMapper productFamilyMapper;

    /**
     * 根据条件及当前页面数据权限查询产品组列表。
     *
     * @param query 查询条件
     * @return 产品组信息列表
     */
    @Override
    public List<ProductFamilyVO> selectProductFamilyList(ProductFamilyDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectProductFamilyList",
                () -> productFamilyMapper.selectProductFamilyList(query));
    }

    /**
     * 查询全部可选产品组。
     *
     * @return 产品组信息列表
     */
    @Override
    public List<ProductFamilyVO> selectProductFamilyOptions() {
        return productFamilyMapper.selectProductFamilyOptions();
    }

    /**
     * 仅根据产品组编码校验唯一性，不排除当前记录。
     *
     * @param productFamilyCode 产品组编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkProductFamilyCodeUnique(String productFamilyCode) {
        return productFamilyMapper.selectByProductFamilyCode(productFamilyCode) == null;
    }

    /**
     * 批量删除产品组信息。
     *
     * @param ids 产品组标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProductFamilyByIds(Long[] ids) {
        List<Long> productGroupIds = Arrays.asList(ids);
        if (productFamilyMapper.countItemsByProductFamilyIds(productGroupIds) > 0) {
            throw new ServiceException("所选产品组已绑定物料，不能删除");
        }
        if (productFamilyMapper.countSpecificationsByProductFamilyIds(productGroupIds) > 0) {
            throw new ServiceException("所选产品组已配置产品组规格，不能删除");
        }
        return removeBatchByIds(productGroupIds) ? ids.length : 0;
    }
}
