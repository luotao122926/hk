package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.ItemSpecificationConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSpecification;
import com.hk.basicdata.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.domain.vo.ItemSpecificationVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ItemSpecificationMapper;
import com.hk.basicdata.service.IItemSpecificationService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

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

    /**
     * 根据条件及当前页面数据权限查询物料规格列表。
     *
     * @param query 查询条件
     * @return 物料规格列表
     */
    @Override
    public List<ItemSpecificationVO> selectItemSpecificationList(ItemSpecificationDTO query) {
        return queryWithDataPermission(ItemSpecificationMapper.class, "selectItemSpecificationList",
                () -> itemSpecificationMapper.selectItemSpecificationList(query));
    }

    /**
     * 校验物料规格是否唯一。
     *
     * @param itemSpecification 物料规格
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
    public int deleteItemSpecificationByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
