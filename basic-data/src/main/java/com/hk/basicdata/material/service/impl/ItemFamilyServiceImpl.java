package com.hk.basicdata.material.service.impl;

import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.dto.ItemFamilyDTO;
import com.hk.basicdata.material.domain.vo.ItemFamilyVO;
import com.hk.basicdata.material.mapper.ItemFamilyMapper;
import com.hk.basicdata.material.service.IItemFamilyService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 物料组信息服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Service
public class ItemFamilyServiceImpl extends BaseServiceImpl<ItemFamilyMapper, ItemFamily, ItemFamilyVO>
        implements IItemFamilyService {

    @Resource
    private ItemFamilyMapper itemFamilyMapper;

    /**
     * 根据条件及当前页面数据权限查询物料组列表。
     *
     * @param query 查询条件
     * @return 物料组信息列表
     */
    @Override
    public List<ItemFamilyVO> selectItemFamilyList(ItemFamilyDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectItemFamilyList",
                () -> itemFamilyMapper.selectItemFamilyList(query));
    }

    /**
     * 查询全部可选物料组。
     *
     * @return 物料组信息列表
     */
    @Override
    public List<ItemFamilyVO> selectItemFamilyOptions() {
        return itemFamilyMapper.selectItemFamilyOptions();
    }

    /**
     * 仅根据物料组编码校验唯一性，不排除当前记录。
     *
     * @param itemFamilyCode 物料组编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkItemFamilyCodeUnique(String itemFamilyCode) {
        return itemFamilyMapper.selectByItemFamilyCode(itemFamilyCode) == null;
    }

    /**
     * 批量删除物料组信息。
     *
     * @param ids 物料组标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteItemFamilyByIds(Long[] ids) {
        List<Long> itemGroupIds = Arrays.asList(ids);
        if (itemFamilyMapper.countItemsByItemFamilyIds(itemGroupIds) > 0) {
            throw new ServiceException("所选物料组已绑定物料，不能删除");
        }
        if (itemFamilyMapper.countSpecificationsByItemFamilyIds(itemGroupIds) > 0) {
            throw new ServiceException("所选物料组已配置物料组规格，不能删除");
        }
        return removeBatchByIds(itemGroupIds) ? ids.length : 0;
    }
}
