package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.convert.ItemSpecificationConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSpecification;
import com.hk.basicdata.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.domain.vo.ItemSpecificationVO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ItemSpecificationMapper;
import com.hk.basicdata.service.IItemSpecificationService;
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
 * 物料规格服务实现。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Service
public class ItemSpecificationServiceImpl extends BaseServiceImpl<ItemSpecificationMapper, ItemSpecification, ItemSpecificationVO>
        implements IItemSpecificationService {

    @Resource
    private ItemSpecificationMapper itemSpecificationMapper;

    @Resource
    private ItemSpecificationConvert itemSpecificationConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private ItemConvert itemConvert;

    /**
     * 根据条件及当前页面数据权限查询物料规格列表。
     *
     * @param query 查询条件
     * @return 物料规格列表
     */
    @Override
    public List<ItemSpecificationVO> selectItemSpecificationList(ItemSpecificationDTO query) {
        List<ItemSpecificationVO> rows = queryWithDataPermission(ItemSpecificationMapper.class, "selectItemSpecificationList",
                () -> itemSpecificationMapper.selectItemSpecificationList(query));
        return invoke(rows, true);
    }

    /**
     * 批量组装物料，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象返回空，保留原集合、顺序及分页信息。
     *
     * @param rows 已经过主查询权限过滤的列表数据
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联组装的原集合
     */
    @Override
    protected List<ItemSpecificationVO> invoke(List<ItemSpecificationVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (ItemSpecificationVO row : rows) {
            if (row.getItemId() != null && row.getItemId() > 0L) {
                ids.add(row.getItemId());
            }
        }
        List<Long> relatedIds = new ArrayList<>(ids);
        Map<Long, ItemVO> relatedById = new HashMap<>();
        for (int offset = 0; offset < relatedIds.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = relatedIds.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, relatedIds.size()));
            List<Item> related;
            if (dataPermission) {
                related = queryWithDataPermission(ItemMapper.class, "selectList",
                        () -> itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getId, batch)));
            } else {
                related = itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getId, batch));
            }
            for (Item record : related) {
                relatedById.put(record.getId(), itemConvert.toVo(record));
            }
        }
        for (ItemSpecificationVO row : rows) {
            row.setItem(relatedById.get(row.getItemId()));
        }
        return rows;
    }

    /**
     * 校验物料规格是否唯一。
     *
     * @param dto 物料规格
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkSpecificationUnique(ItemSpecificationDTO dto) {
        ItemSpecification itemSpecification = itemSpecificationConvert.toEntity(dto);
        Long currentId = StringUtils.isNull(itemSpecification.getId()) ? -1L : itemSpecification.getId();
        ItemSpecificationVO source = itemSpecificationMapper.selectByItemAndSpecification(
                itemSpecification.getItemId(), itemSpecification.getSpecification());
        ItemSpecification existing = source == null ? null : itemSpecificationConvert.toEntityFromVo(source);
        return StringUtils.isNull(existing) || existing.getId().longValue() == currentId.longValue();
    }

    /**
     * 校验并补全物料信息。
     *
     * @param itemSpecification 物料规格
     */
    @Override
    public void normalizeItem(ItemSpecification itemSpecification) {
        Item item = itemMapper.selectById(itemSpecification.getItemId());
        if (StringUtils.isNull(item)) {
            throw new ServiceException("所选物料不存在");
        }
        itemSpecification.setItemCode(item.getMaterialCode());
        itemSpecification.setItemName(item.getMaterialName());
    }

    /**
     * 批量删除物料规格。
     *
     * @param ids 物料规格标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteItemSpecificationByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
