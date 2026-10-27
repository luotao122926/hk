package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ProductFamilyConvert;
import com.hk.basicdata.domain.ProductFamily;
import com.hk.basicdata.domain.ProductGroupSpecification;
import com.hk.basicdata.domain.dto.ProductGroupSpecificationDTO;
import com.hk.basicdata.domain.vo.ProductGroupSpecificationVO;
import com.hk.basicdata.domain.vo.ProductFamilyVO;
import com.hk.basicdata.mapper.ProductFamilyMapper;
import com.hk.basicdata.mapper.ProductGroupSpecificationMapper;
import com.hk.basicdata.service.IProductGroupSpecificationService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    private ProductFamilyMapper productFamilyMapper;

    @Resource
    private ProductFamilyConvert productFamilyConvert;

    /**
     * 根据条件及当前页面数据权限查询产品组规格列表。
     *
     * @param query 查询条件
     * @return 产品组规格列表
     */
    @Override
    public List<ProductGroupSpecificationVO> selectProductGroupSpecificationList(
            ProductGroupSpecificationDTO query) {
        List<ProductGroupSpecificationVO> rows = queryWithDataPermission(ProductGroupSpecificationMapper.class, "selectProductGroupSpecificationList",
                () -> productGroupSpecificationMapper.selectProductGroupSpecificationList(query));
        return invoke(rows, true);
    }

    /**
     * 批量组装产品组，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象返回空，保留原集合、顺序及分页信息。
     *
     * @param rows 已经过主查询权限过滤的列表数据
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联组装的原集合
     */
    @Override
    protected List<ProductGroupSpecificationVO> invoke(List<ProductGroupSpecificationVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (ProductGroupSpecificationVO row : rows) {
            if (row.getProductGroupId() != null && row.getProductGroupId() > 0L) {
                ids.add(row.getProductGroupId());
            }
        }
        List<Long> relatedIds = new ArrayList<>(ids);
        Map<Long, ProductFamilyVO> relatedById = new HashMap<>();
        for (int offset = 0; offset < relatedIds.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = relatedIds.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, relatedIds.size()));
            List<ProductFamily> related;
            if (dataPermission) {
                related = queryWithDataPermission(ProductFamilyMapper.class, "selectList",
                        () -> productFamilyMapper.selectList(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getId, batch)));
            } else {
                related = productFamilyMapper.selectList(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getId, batch));
            }
            for (ProductFamily record : related) {
                relatedById.put(record.getId(), productFamilyConvert.toVo(record));
            }
        }
        for (ProductGroupSpecificationVO row : rows) {
            row.setProductFamily(relatedById.get(row.getProductGroupId()));
        }
        return rows;
    }

    /**
     * 仅根据产品组标识、规格校验唯一性，不排除当前记录。
     *
     * @param productGroupId 产品组标识
     * @param specification 规格
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkSpecificationUnique(Long productGroupId, String specification) {
        return productGroupSpecificationMapper.selectByProductFamilyAndSpecification(productGroupId, specification) == null;
    }

    /**
     * 校验并补全产品组信息。
     *
     * @param productGroupSpecification 产品组规格
     */
    @Override
    public void normalizeProductFamily(ProductGroupSpecification productGroupSpecification) {
        ProductFamily productFamily = productFamilyMapper.selectById(productGroupSpecification.getProductGroupId());
        if (StringUtils.isNull(productFamily)) {
            throw new ServiceException("所选产品组不存在");
        }
        productGroupSpecification.setProductGroupCode(productFamily.getProductFamilyCode());
        productGroupSpecification.setProductGroupName(productFamily.getProductFamilyName());
    }

    /**
     * 批量删除产品组规格。
     *
     * @param ids 产品组规格标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProductGroupSpecificationByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
