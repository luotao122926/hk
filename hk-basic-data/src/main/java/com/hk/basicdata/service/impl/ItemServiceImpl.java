package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.constant.ItemConstants;
import com.hk.basicdata.convert.ProductFamilyConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ProductFamily;
import com.hk.basicdata.domain.dto.ItemDTO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.basicdata.domain.vo.ProductFamilyVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ProductFamilyMapper;
import com.hk.basicdata.service.IItemService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.utils.DictUtils;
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
 * 物料主数据服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@Service
public class ItemServiceImpl extends BaseServiceImpl<ItemMapper, Item, ItemVO> implements IItemService {

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private ProductFamilyMapper productFamilyMapper;

    @Resource
    private ProductFamilyConvert productFamilyConvert;

    /**
     * 根据条件查询物料主数据列表。
     *
     * @param query 查询条件
     * @return 物料主数据列表
     */
    @Override
    public List<ItemVO> selectItemList(ItemDTO query) {
        List<ItemVO> rows = queryWithDataPermission(ItemMapper.class, "selectItemList",
                Item.class, "i", Map.of("productFamilyName", "pg.product_family_name"),
                () -> itemMapper.selectItemList(query));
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
    protected List<ItemVO> invoke(List<ItemVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<String> ids = new LinkedHashSet<>();
        for (ItemVO row : rows) {
            if (StringUtils.isNotBlank(row.getProductFamilyId())) {
                ids.add(row.getProductFamilyId());
            }
        }
        List<String> relatedIds = new ArrayList<>(ids);
        Map<String, ProductFamilyVO> relatedById = new HashMap<>();
        for (int offset = 0; offset < relatedIds.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = relatedIds.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, relatedIds.size()));
            List<ProductFamily> related;
            if (dataPermission) {
                related = queryWithDataPermission(ProductFamilyMapper.class, "selectList",
                        Map.of("productFamilyName", "product_family.product_family_name",
                                "productFamilyId", "cast(product_family.id as char(20))"),
                        () -> productFamilyMapper.selectList(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getId, batch)));
            } else {
                related = productFamilyMapper.selectList(Wrappers.<ProductFamily>lambdaQuery().in(ProductFamily::getId, batch));
            }
            for (ProductFamily record : related) {
                relatedById.put(String.valueOf(record.getId()), productFamilyConvert.toVo(record));
            }
        }
        for (ItemVO row : rows) {
            ProductFamilyVO productFamily = relatedById.get(row.getProductFamilyId());
            row.setProductFamily(productFamily);
            row.setProductFamilyName(productFamily == null ? null : productFamily.getProductFamilyName());
        }
        return rows;
    }

    /**
     * 查询全部可选物料。
     *
     * @return 物料主数据列表
     */
    @Override
    public List<ItemVO> selectItemOptions() {
        return itemMapper.selectItemOptions();
    }

    /**
     * 仅根据物料代码校验唯一性，不排除当前记录。
     *
     * @param itemCode 物料代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkItemCodeUnique(String itemCode) {
        return itemMapper.selectByItemCode(itemCode) == null;
    }

    /**
     * 校验计量单位字典引用有效性。
     *
     * @param dto 物料主数据
     */
    @Override
    public void validateReferences(ItemDTO dto) {
        if (!DictUtils.getRequiredDictValues(ItemConstants.UOM_DICT_TYPE).contains(dto.getUom())) {
            throw new ServiceException("计量单位不在启用的数据字典中");
        }
    }

    /**
     * 批量删除物料主数据。
     *
     * @param ids 物料标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteItemByIds(Long[] ids) {
        List<Long> itemIds = Arrays.asList(ids);
        if (itemMapper.countSubstitutesByItemIds(itemIds) > 0) {
            throw new ServiceException("所选物料已配置替代关系，不能删除");
        }
        if (itemMapper.countSpecificationsByItemIds(itemIds) > 0) {
            throw new ServiceException("所选物料已配置物料规格，不能删除");
        }
        return removeBatchByIds(itemIds) ? ids.length : 0;
    }
}
