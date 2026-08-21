package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.mapper.ProductGroupMapper;
import com.hk.basicdata.service.IProductGroupService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 产品组信息服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Service
public class ProductGroupServiceImpl extends ServiceImpl<ProductGroupMapper, ProductGroup>
        implements IProductGroupService {

    /**
     * 产品组信息数据访问接口。
     */
    @Resource
    private ProductGroupMapper productGroupMapper;

    /**
     * 根据条件查询产品组列表。
     *
     * @param productGroup 查询条件
     * @return 产品组信息列表
     */
    @Override
    public List<ProductGroup> selectProductGroupList(ProductGroup productGroup) {
        return productGroupMapper.selectProductGroupList(productGroup);
    }

    /**
     * 查询全部可选产品组。
     *
     * @return 产品组信息列表
     */
    @Override
    public List<ProductGroup> selectProductGroupOptions() {
        return productGroupMapper.selectProductGroupOptions();
    }

    /**
     * 校验产品组代码是否唯一。
     *
     * @param productGroup 产品组信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkProductGroupCodeUnique(ProductGroup productGroup) {
        Long productGroupId = StringUtils.isNull(productGroup.getId()) ? -1L : productGroup.getId();
        ProductGroup existingProductGroup = productGroupMapper.selectByProductGroupCode(
                productGroup.getProductGroupCode());
        return StringUtils.isNull(existingProductGroup)
                || existingProductGroup.getId().longValue() == productGroupId.longValue();
    }

    /**
     * 批量删除产品组信息。
     *
     * @param ids 产品组标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteProductGroupByIds(Long[] ids) {
        List<Long> productGroupIds = Arrays.asList(ids);
        if (productGroupMapper.countItemsByProductGroupIds(productGroupIds) > 0) {
            throw new ServiceException("所选产品组已绑定物料，不能删除");
        }
        if (productGroupMapper.countSpecificationsByProductGroupIds(productGroupIds) > 0) {
            throw new ServiceException("所选产品组已配置产品组规格，不能删除");
        }
        return removeBatchByIds(productGroupIds) ? ids.length : 0;
    }
}
