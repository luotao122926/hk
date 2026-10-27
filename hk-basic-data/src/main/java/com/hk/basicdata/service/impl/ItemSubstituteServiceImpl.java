package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSubstitute;
import com.hk.basicdata.domain.dto.ItemSubstituteDTO;
import com.hk.basicdata.domain.vo.ItemSubstituteVO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ItemSubstituteMapper;
import com.hk.basicdata.service.IItemSubstituteService;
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
    private ItemMapper itemMapper;

    @Resource
    private ItemConvert itemConvert;

    /**
     * 根据条件及当前页面数据权限查询物料替代料关系列表。
     *
     * @param query 查询条件
     * @return 物料替代料关系列表
     */
    @Override
    public List<ItemSubstituteVO> selectItemSubstituteList(ItemSubstituteDTO query) {
        List<ItemSubstituteVO> rows = queryWithDataPermission(ItemSubstituteMapper.class, "selectItemSubstituteList",
                () -> itemSubstituteMapper.selectItemSubstituteList(query));
        return invoke(rows, true);
    }

    /**
     * 批量组装原物料与替代物料，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象返回空，保留原集合、顺序及分页信息。
     *
     * @param rows 已经过主查询权限过滤的列表数据
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联组装的原集合
     */
    @Override
    protected List<ItemSubstituteVO> invoke(List<ItemSubstituteVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<String> ids = new LinkedHashSet<>();
        for (ItemSubstituteVO row : rows) {
            if (StringUtils.isNotBlank(row.getPrimaryItemCode())) {
                ids.add(row.getPrimaryItemCode());
            }
            if (StringUtils.isNotBlank(row.getSubstituteItemCode())) {
                ids.add(row.getSubstituteItemCode());
            }
        }
        List<String> relatedIds = new ArrayList<>(ids);
        Map<String, ItemVO> relatedById = new HashMap<>();
        for (int offset = 0; offset < relatedIds.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = relatedIds.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, relatedIds.size()));
            List<Item> related;
            if (dataPermission) {
                related = queryWithDataPermission(ItemMapper.class, "selectList",
                        () -> itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch)));
            } else {
                related = itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch));
            }
            for (Item record : related) {
                relatedById.put(record.getItemCode(), itemConvert.toVo(record));
            }
        }
        for (ItemSubstituteVO row : rows) {
            row.setItem(relatedById.get(row.getPrimaryItemCode()));
            row.setPrimaryItemName(row.getItem() == null ? null : row.getItem().getItemName());
            row.setSubstituteItem(relatedById.get(row.getSubstituteItemCode()));
            row.setSubstituteItemName(row.getSubstituteItem() == null ? null : row.getSubstituteItem().getItemName());
        }
        return rows;
    }

    /**
     * 仅根据物料标识、替代料标识校验唯一性，不排除当前记录。
     *
     * @param primaryItemCode 物料标识
     * @param substituteItemCode 替代料标识
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkRelationUnique(String primaryItemCode, String substituteItemCode) {
        return itemSubstituteMapper.selectByRelation(primaryItemCode, substituteItemCode) == null;
    }

    /**
     * 校验并补全原物料与替代料信息。
     *
     * @param itemSubstitute 替代关系
     */
    @Override
    public void normalizeItems(ItemSubstitute itemSubstitute) {
        if (itemSubstitute.getPrimaryItemCode().equalsIgnoreCase(itemSubstitute.getSubstituteItemCode())) {
            throw new ServiceException("主物料与替代物料不能相同");
        }
        List<Item> items = itemMapper.selectList(Wrappers.<Item>lambdaQuery()
                .in(Item::getItemCode, List.of(itemSubstitute.getPrimaryItemCode(), itemSubstitute.getSubstituteItemCode())));
        Set<String> codes = new LinkedHashSet<>();
        for (Item item : items) {
            codes.add(item.getItemCode());
        }
        if (!codes.contains(itemSubstitute.getPrimaryItemCode()) || !codes.contains(itemSubstitute.getSubstituteItemCode())) {
            throw new ServiceException("主物料代码或替代物料代码不存在");
        }
    }

    /**
     * 批量删除物料替代料关系。
     *
     * @param ids 替代关系标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteItemSubstituteByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
