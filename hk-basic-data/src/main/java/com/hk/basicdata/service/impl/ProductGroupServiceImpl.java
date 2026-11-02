package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.ProductGroupConvert;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.dto.ProductGroupDTO;
import com.hk.basicdata.domain.vo.ProductGroupVO;
import com.hk.basicdata.mapper.ProductGroupMapper;
import com.hk.basicdata.service.IProductGroupService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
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
public class ProductGroupServiceImpl extends BaseServiceImpl<ProductGroupMapper, ProductGroup, ProductGroupVO>
        implements IProductGroupService {

    @Resource
    private ProductGroupMapper productGroupMapper;

    @Resource
    private ProductGroupConvert productGroupConvert;

    /**
     * 根据条件及当前页面数据权限查询产品组列表。
     *
     * @param query 查询条件
     * @return 产品组信息列表
     */
    @Override
    public List<ProductGroupVO> selectProductGroupList(ProductGroupDTO query) {
        return queryWithDataPermission(ProductGroupMapper.class, "selectProductGroupList",
                () -> productGroupMapper.selectProductGroupList(query));
    }

    /**
     * 查询全部可选产品组。
     *
     * @return 产品组信息列表
     */
    @Override
    public List<ProductGroupVO> selectProductGroupOptions() {
        return productGroupMapper.selectProductGroupOptions();
    }

    /**
     * 校验产品组代码是否唯一。
     *
     * @param dto 产品组信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkProductGroupCodeUnique(ProductGroupDTO dto) {
        ProductGroup productGroup = productGroupConvert.toEntity(dto);
        Long productGroupId = StringUtils.isNull(productGroup.getId()) ? -1L : productGroup.getId();
        ProductGroupVO source = productGroupMapper.selectByProductGroupCode(
                productGroup.getProductGroupCode());
        ProductGroup existingProductGroup = source == null ? null : productGroupConvert.toEntityFromVo(source);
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
    @Transactional(rollbackFor = Exception.class)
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
