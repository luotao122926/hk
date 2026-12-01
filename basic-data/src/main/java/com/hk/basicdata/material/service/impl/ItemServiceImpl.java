package com.hk.basicdata.material.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.constant.ItemConstants;
import com.hk.basicdata.material.convert.ItemFamilyConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.convert.ItemConvert;
import com.hk.basicdata.api.domain.dto.ItemSnapshotQueryApiDTO;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.vo.ItemVO;
import com.hk.basicdata.material.domain.vo.ItemFamilyVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.material.mapper.ItemFamilyMapper;
import com.hk.basicdata.material.service.IItemService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.api.dictionary.utils.DictUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 物料主数据服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@Service
public class ItemServiceImpl extends BaseServiceImpl<ItemMapper, Item, ItemVO> implements IItemService {

    @Resource
    private ItemConvert itemConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private ItemFamilyMapper itemFamilyMapper;

    @Resource
    private ItemFamilyConvert itemFamilyConvert;

    /**
     * 根据条件查询物料主数据列表。
     *
     * @param query 查询条件
     * @return 物料主数据列表
     */
    @Override
    public List<ItemVO> selectItemList(ItemDTO query) {
        List<ItemVO> rows = queryWithDataPermission(query != null && query.isSkipDataPermission(), ItemMapper.class, "selectItemList",
                Item.class, "i", Map.of("itemFamilyName", "pg.item_family_name"),
                () -> itemMapper.selectItemList(query));
        return invoke(rows, query == null || !query.isSkipDataPermission());
    }

    /**
     * 批量组装物料组，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象返回空，保留原集合、顺序及分页信息。
     *
     * @param rows           已经过主查询权限过滤的列表数据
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
            if (StringUtils.isNotBlank(row.getItemFamilyId())) {
                ids.add(row.getItemFamilyId());
            }
        }
        List<String> relatedIds = new ArrayList<>(ids);
        Map<String, ItemFamilyVO> relatedById = new HashMap<>();
        List<ItemFamily> related = BatchQueryUtils.query(relatedIds, batch -> {
            if (dataPermission) {
                return queryWithDataPermission(ItemFamilyMapper.class, "selectList",
                        Map.of("itemFamilyName", "item_family.item_family_name",
                                "itemFamilyId", "cast(item_family.id as char(20))"),
                        () -> itemFamilyMapper.selectList(Wrappers.<ItemFamily>lambdaQuery().in(ItemFamily::getId, batch)));
            } else {
                return itemFamilyMapper.selectList(Wrappers.<ItemFamily>lambdaQuery().in(ItemFamily::getId, batch));
            }
        });
        for (ItemFamily record : related) {
            relatedById.put(String.valueOf(record.getId()), itemFamilyConvert.toVo(record));
        }
        for (ItemVO row : rows) {
            ItemFamilyVO itemFamily = relatedById.get(row.getItemFamilyId());
            row.setItemFamily(itemFamily);
            row.setItemFamilyName(itemFamily == null ? null : itemFamily.getItemFamilyName());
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
        if (StringUtils.isNotBlank(dto.getItemFamilyId())) {
            ItemFamily family;
            try {
                family = itemFamilyMapper.selectById(Long.valueOf(dto.getItemFamilyId()));
            } catch (NumberFormatException exception) {
                throw new ServiceException("产品大类标识不合法");
            }
            if (family == null) {
                throw new ServiceException("产品大类不存在");
            }
            dto.setItemFamilyCode(family.getItemFamilyCode());
            dto.setItemFamilyName(family.getItemFamilyName());
        } else {
            dto.setItemFamilyId(null);
            dto.setItemFamilyCode(null);
            dto.setItemFamilyName(null);
        }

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



    /**
     * 在当前租户内批量读取指定物料，避免空条件查询全量。
     *
     * @param query 物料编码集合
     * @return 物料快照集合
     */
    @Override
    public List<ItemSnapshotApiVO> selectItemSnapshots(ItemSnapshotQueryApiDTO query) {
        if (query == null || query.getItemCodes() == null || query.getItemCodes().isEmpty()) {
            return List.of();
        }
        return list(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, query.getItemCodes()))
                .stream().map(itemConvert::toSnapshot).toList();
    }
}
