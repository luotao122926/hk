package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.ProductGroupSpecificationConvert;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.ProductGroupSpecification;
import com.hk.basicdata.domain.dto.ProductGroupSpecificationDTO;
import com.hk.basicdata.domain.vo.ProductGroupSpecificationVO;
import com.hk.basicdata.mapper.ProductGroupMapper;
import com.hk.basicdata.mapper.ProductGroupSpecificationMapper;
import com.hk.basicdata.service.IProductGroupSpecificationService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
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
        extends BaseServiceImpl<ProductGroupSpecificationMapper, ProductGroupSpecification, ProductGroupSpecificationVO>
        implements IProductGroupSpecificationService {

    @Resource
    private ProductGroupSpecificationMapper productGroupSpecificationMapper;

    @Resource
    private ProductGroupSpecificationConvert productGroupSpecificationConvert;

    @Resource
    private ProductGroupMapper productGroupMapper;

    /**
     * 根据条件及当前页面数据权限查询产品组规格列表。
     *
     * @param query 查询条件
     * @return 产品组规格列表
     */
    @Override
    public List<ProductGroupSpecificationVO> selectProductGroupSpecificationList(
            ProductGroupSpecificationDTO query) {
        return queryWithDataPermission(ProductGroupSpecificationMapper.class, "selectProductGroupSpecificationList",
                () -> productGroupSpecificationMapper.selectProductGroupSpecificationList(query));
    }

    /**
     * 校验产品组规格是否唯一。
     *
     * @param productGroupSpecification 产品组规格
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkSpecificationUnique(ProductGroupSpecificationDTO dto) {
        ProductGroupSpecification productGroupSpecification = productGroupSpecificationConvert.toEntity(dto);
        Long currentId = StringUtils.isNull(productGroupSpecification.getId())
                ? -1L : productGroupSpecification.getId();
        ProductGroupSpecificationVO source =
                productGroupSpecificationMapper.selectByProductGroupAndSpecification(
                        productGroupSpecification.getProductGroupId(), productGroupSpecification.getSpecification());
        ProductGroupSpecification existing = source == null
                ? null : productGroupSpecificationConvert.toEntityFromVo(source);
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
