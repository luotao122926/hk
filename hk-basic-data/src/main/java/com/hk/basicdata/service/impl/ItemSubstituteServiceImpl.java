package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.ItemSubstituteConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSubstitute;
import com.hk.basicdata.domain.dto.ItemSubstituteDTO;
import com.hk.basicdata.domain.vo.ItemSubstituteVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ItemSubstituteMapper;
import com.hk.basicdata.service.IItemSubstituteService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 物料替代料关系服务实现。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
@Service
public class ItemSubstituteServiceImpl extends BaseServiceImpl<ItemSubstituteMapper, ItemSubstitute, ItemSubstituteVO>
        implements IItemSubstituteService {

    @Resource
    private ItemSubstituteMapper itemSubstituteMapper;

    @Resource
    private ItemSubstituteConvert itemSubstituteConvert;

    @Resource
    private ItemMapper itemMapper;

    /**
     * 根据条件及当前页面数据权限查询物料替代料关系列表。
     *
     * @param query 查询条件
     * @return 物料替代料关系列表
     */
    @Override
    public List<ItemSubstituteVO> selectItemSubstituteList(ItemSubstituteDTO query) {
        return queryWithDataPermission(ItemSubstituteMapper.class, "selectItemSubstituteList",
                () -> itemSubstituteMapper.selectItemSubstituteList(query));
    }

    /**
     * 校验替代关系是否唯一。
     *
     * @param dto 替代关系
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkRelationUnique(ItemSubstituteDTO dto) {
        ItemSubstitute itemSubstitute = itemSubstituteConvert.toEntity(dto);
        Long relationId = StringUtils.isNull(itemSubstitute.getId()) ? -1L : itemSubstitute.getId();
        ItemSubstituteVO source = itemSubstituteMapper.selectByRelation(
                itemSubstitute.getItemId(), itemSubstitute.getSubstituteItemId(), itemSubstitute.getEffectiveTime());
        ItemSubstitute existingRelation = source == null ? null : itemSubstituteConvert.toEntityFromVo(source);
        return StringUtils.isNull(existingRelation)
                || existingRelation.getId().longValue() == relationId.longValue();
    }

    /**
     * 校验并补全原物料与替代料信息。
     *
     * @param itemSubstitute 替代关系
     */
    @Override
    public void normalizeItems(ItemSubstitute itemSubstitute) {
        if (itemSubstitute.getItemId().equals(itemSubstitute.getSubstituteItemId())) {
            throw new ServiceException("原物料与替代料不能相同");
        }
        Item item = itemMapper.selectById(itemSubstitute.getItemId());
        Item substituteItem = itemMapper.selectById(itemSubstitute.getSubstituteItemId());
        if (StringUtils.isNull(item)) {
            throw new ServiceException("所选原物料不存在");
        }
        if (StringUtils.isNull(substituteItem)) {
            throw new ServiceException("所选替代料不存在");
        }
        itemSubstitute.setItemCode(item.getMaterialCode());
        itemSubstitute.setItemName(item.getMaterialName());
        itemSubstitute.setSubstituteItemCode(substituteItem.getMaterialCode());
        itemSubstitute.setSubstituteItemName(substituteItem.getMaterialName());
    }

    /**
     * 批量删除物料替代料关系。
     *
     * @param ids 替代关系标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteItemSubstituteByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
