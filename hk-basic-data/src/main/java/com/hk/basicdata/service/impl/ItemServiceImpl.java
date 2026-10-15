package com.hk.basicdata.service.impl;

import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.dto.ItemDTO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ProductGroupMapper;
import com.hk.basicdata.service.IItemService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.hk.common.security.permission.DataPermission;

import java.util.Arrays;
import java.util.List;

/**
 * 物料主数据服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@Service
public class ItemServiceImpl extends BatchServiceImpl<ItemMapper, Item>
        implements IItemService {

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private ItemConvert itemConvert;

    @Resource
    private ProductGroupMapper productGroupMapper;

    /**
     * 根据条件查询物料主数据列表。
     *
     * @param query 查询条件
     * @return 物料主数据列表
     */
    @Override
    @DataPermission
    public List<ItemVO> selectItemList(ItemDTO query) {
        return itemMapper.selectItemList(query);
    }

    /**
     * 查询全部可选物料。
     *
     * @return 物料主数据列表
     */
    @Override
    @DataPermission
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
        Long materialId = StringUtils.isNull(item.getId()) ? -1L : item.getId();
        ItemVO source = itemMapper.selectByMaterialCode(item.getMaterialCode());
        Item existingMaterial = source == null ? null : itemConvert.toEntityFromVo(source);
        return StringUtils.isNull(existingMaterial)
                || existingMaterial.getId().longValue() == materialId.longValue();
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
