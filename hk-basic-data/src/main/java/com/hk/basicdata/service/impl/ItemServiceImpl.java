package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.convert.ProductGroupConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.dto.ItemDTO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.basicdata.domain.vo.ProductGroupVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ProductGroupMapper;
import com.hk.basicdata.service.IItemService;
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
    private ItemConvert itemConvert;

    @Resource
    private ProductGroupMapper productGroupMapper;

    @Resource
    private ProductGroupConvert productGroupConvert;

    /**
     * 根据条件查询物料主数据列表。
     *
     * @param query 查询条件
     * @return 物料主数据列表
     */
    @Override
    public List<ItemVO> selectItemList(ItemDTO query) {
        List<ItemVO> rows = queryWithDataPermission(ItemMapper.class, "selectItemList", () -> itemMapper.selectItemList(query));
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
        Set<Long> ids = new LinkedHashSet<>();
        for (ItemVO row : rows) {
            if (row.getProductGroupId() != null && row.getProductGroupId() > 0L) {
                ids.add(row.getProductGroupId());
            }
        }
        List<Long> relatedIds = new ArrayList<>(ids);
        Map<Long, ProductGroupVO> relatedById = new HashMap<>();
        for (int offset = 0; offset < relatedIds.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = relatedIds.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, relatedIds.size()));
            List<ProductGroup> related;
            if (dataPermission) {
                related = queryWithDataPermission(ProductGroupMapper.class, "selectList",
                        () -> productGroupMapper.selectList(Wrappers.<ProductGroup>lambdaQuery().in(ProductGroup::getId, batch)));
            } else {
                related = productGroupMapper.selectList(Wrappers.<ProductGroup>lambdaQuery().in(ProductGroup::getId, batch));
            }
            for (ProductGroup record : related) {
                relatedById.put(record.getId(), productGroupConvert.toVo(record));
            }
        }
        for (ItemVO row : rows) {
            row.setProductGroup(relatedById.get(row.getProductGroupId()));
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
     * 校验物料代码是否唯一。
     *
     * @param dto 物料主数据
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkMaterialCodeUnique(ItemDTO dto) {
        Item item = itemConvert.toEntity(dto);
        long materialId = StringUtils.isNull(item.getId()) ? -1L : item.getId();
        ItemVO source = itemMapper.selectByMaterialCode(item.getMaterialCode());
        Item existingMaterial = source == null ? null : itemConvert.toEntityFromVo(source);
        return StringUtils.isNull(existingMaterial)
                || existingMaterial.getId() == materialId;
    }

    /**
     * 校验并补全产品组信息。
     *
     * @param item 物料主数据
     */
    @Override
    public void normalizeProductGroup(Item item) {
        ProductGroup productGroup = productGroupMapper.selectById(item.getProductGroupId());
        if (StringUtils.isNull(productGroup)) {
            throw new ServiceException("所选产品组不存在");
        }
        item.setProductGroupCode(productGroup.getProductGroupCode());
        item.setProductGroupName(productGroup.getProductGroupName());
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
