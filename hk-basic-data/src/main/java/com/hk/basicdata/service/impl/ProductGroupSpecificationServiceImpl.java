package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.ProductGroupSpecification;
import com.hk.basicdata.mapper.ProductGroupMapper;
import com.hk.basicdata.mapper.ProductGroupSpecificationMapper;
import com.hk.basicdata.service.IProductGroupSpecificationService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 产品组规格服务实现。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Service
public class ProductGroupSpecificationServiceImpl
        extends ServiceImpl<ProductGroupSpecificationMapper, ProductGroupSpecification>
        implements IProductGroupSpecificationService {

    /**
     * 产品组规格数据访问接口。
     */
    @Resource
    private ProductGroupSpecificationMapper productGroupSpecificationMapper;

    /**
     * 产品组信息数据访问接口。
     */
    @Resource
    private ProductGroupMapper productGroupMapper;

    /**
     * 根据条件查询产品组规格列表。
     *
     * @param productGroupSpecification 查询条件
     * @return 产品组规格列表
     */
    @Override
    public List<ProductGroupSpecification> selectProductGroupSpecificationList(
            ProductGroupSpecification productGroupSpecification) {
        return productGroupSpecificationMapper.selectProductGroupSpecificationList(productGroupSpecification);
    }

    /**
     * 校验产品组规格是否唯一。
     *
     * @param productGroupSpecification 产品组规格
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkSpecificationUnique(ProductGroupSpecification productGroupSpecification) {
        Long currentId = StringUtils.isNull(productGroupSpecification.getId())
                ? -1L : productGroupSpecification.getId();
        ProductGroupSpecification existing = productGroupSpecificationMapper.selectByProductGroupAndSpecification(
                productGroupSpecification.getProductGroupId(), productGroupSpecification.getSpecification());
        return StringUtils.isNull(existing) || existing.getId().longValue() == currentId.longValue();
    }

    /**
     * 校验并补全产品组信息。
     *
     * @param productGroupSpecification 产品组规格
     */
    @Override
    public void normalizeProductGroup(ProductGroupSpecification productGroupSpecification) {
        ProductGroup productGroup = productGroupMapper.selectById(productGroupSpecification.getProductGroupId());
        if (StringUtils.isNull(productGroup)) {
            throw new ServiceException("所选产品组不存在");
        }
        productGroupSpecification.setProductGroupCode(productGroup.getProductGroupCode());
        productGroupSpecification.setProductGroupName(productGroup.getProductGroupName());
    }

    /**
     * 批量删除产品组规格。
     *
     * @param ids 产品组规格标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteProductGroupSpecificationByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
