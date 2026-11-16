package com.hk.basicdata.material.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ItemFamilyConvert;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.ItemGroupSpecification;
import com.hk.basicdata.material.domain.dto.ItemGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemFamilyVO;
import com.hk.basicdata.material.domain.vo.ItemGroupSpecificationVO;
import com.hk.basicdata.material.mapper.ItemFamilyMapper;
import com.hk.basicdata.material.mapper.ItemGroupSpecificationMapper;
import com.hk.basicdata.material.service.IItemGroupSpecificationService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 物料组规格服务实现。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Service
public class ItemGroupSpecificationServiceImpl
        extends BaseServiceImpl<ItemGroupSpecificationMapper, ItemGroupSpecification, ItemGroupSpecificationVO>
        implements IItemGroupSpecificationService {

    @Resource
    private ItemGroupSpecificationMapper itemGroupSpecificationMapper;

    @Resource
    private ItemFamilyMapper itemFamilyMapper;

    @Resource
    private ItemFamilyConvert itemFamilyConvert;

    /**
     * 根据条件及当前页面数据权限查询物料组规格列表。
     *
     * @param query 查询条件
     * @return 物料组规格列表
     */
    @Override
    public List<ItemGroupSpecificationVO> selectItemGroupSpecificationList(
            ItemGroupSpecificationDTO query) {
        List<ItemGroupSpecificationVO> rows = queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectItemGroupSpecificationList",
                () -> itemGroupSpecificationMapper.selectItemGroupSpecificationList(query));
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
    protected List<ItemGroupSpecificationVO> invoke(List<ItemGroupSpecificationVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (ItemGroupSpecificationVO row : rows) {
            if (row.getItemGroupId() != null && row.getItemGroupId() > 0L) {
                ids.add(row.getItemGroupId());
            }
        }
        List<Long> relatedIds = new ArrayList<>(ids);
        Map<Long, ItemFamilyVO> relatedById = new HashMap<>();
        List<ItemFamily> related = BatchQueryUtils.query(relatedIds, batch -> {
            if (dataPermission) {
                return queryWithDataPermission(ItemFamilyMapper.class, "selectList",
                        () -> itemFamilyMapper.selectList(Wrappers.<ItemFamily>lambdaQuery().in(ItemFamily::getId, batch)));
            } else {
                return itemFamilyMapper.selectList(Wrappers.<ItemFamily>lambdaQuery().in(ItemFamily::getId, batch));
            }
        });
        for (ItemFamily record : related) {
            relatedById.put(record.getId(), itemFamilyConvert.toVo(record));
        }
        for (ItemGroupSpecificationVO row : rows) {
            row.setItemFamily(relatedById.get(row.getItemGroupId()));
        }
        return rows;
    }

    /**
     * 仅根据物料组标识、规格校验唯一性，不排除当前记录。
     *
     * @param itemGroupId 物料组标识
     * @param specification  规格
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkSpecificationUnique(Long itemGroupId, String specification) {
        return itemGroupSpecificationMapper.selectByItemFamilyAndSpecification(itemGroupId, specification) == null;
    }

    /**
     * 校验并补全物料组信息。
     *
     * @param itemGroupSpecification 物料组规格
     */
    @Override
    public void normalizeItemFamily(ItemGroupSpecification itemGroupSpecification) {
        ItemFamily itemFamily = itemFamilyMapper.selectById(itemGroupSpecification.getItemGroupId());
        if (StringUtils.isNull(itemFamily)) {
            throw new ServiceException("所选物料组不存在");
        }
        itemGroupSpecification.setItemGroupCode(itemFamily.getItemFamilyCode());
        itemGroupSpecification.setItemGroupName(itemFamily.getItemFamilyName());
    }

    /**
     * 批量删除物料组规格。
     *
     * @param ids 物料组规格标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteItemGroupSpecificationByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
