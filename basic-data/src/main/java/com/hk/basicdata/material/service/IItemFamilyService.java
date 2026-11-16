package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.dto.ItemFamilyDTO;
import com.hk.basicdata.material.domain.vo.ItemFamilyVO;

import java.util.List;

/**
 * 物料组信息服务。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
public interface IItemFamilyService extends IService<ItemFamily> {

    /**
     * 根据条件查询物料组列表。
     *
     * @param query 查询条件
     * @return 物料组信息列表
     */
    List<ItemFamilyVO> selectItemFamilyList(ItemFamilyDTO query);

    /**
     * 查询全部可选物料组。
     *
     * @return 物料组信息列表
     */
    List<ItemFamilyVO> selectItemFamilyOptions();

    /**
     * 仅根据物料组编码校验唯一性，不排除当前记录。
     *
     * @param itemFamilyCode 物料组编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkItemFamilyCodeUnique(String itemFamilyCode);

    /**
     * 批量删除物料组信息。
     *
     * @param ids 物料组标识数组
     * @return 删除的数据量
     */
    int deleteItemFamilyByIds(Long[] ids);
}
