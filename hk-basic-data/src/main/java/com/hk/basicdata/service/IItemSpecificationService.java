package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.ItemSpecification;

import java.util.List;

/**
 * 物料规格服务。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
public interface IItemSpecificationService extends IService<ItemSpecification> {

    /**
     * 根据条件查询物料规格列表。
     *
     * @param itemSpecification 查询条件
     * @return 物料规格列表
     */
    List<ItemSpecification> selectItemSpecificationList(ItemSpecification itemSpecification);

    /**
     * 校验物料规格是否唯一。
     *
     * @param itemSpecification 物料规格
     * @return 唯一时返回 true
     */
    boolean checkSpecificationUnique(ItemSpecification itemSpecification);

    /**
     * 校验并补全物料信息。
     *
     * @param itemSpecification 物料规格
     */
    void normalizeItem(ItemSpecification itemSpecification);

    /**
     * 批量删除物料规格。
     *
     * @param ids 物料规格标识数组
     * @return 删除的数据量
     */
    int deleteItemSpecificationByIds(Long[] ids);
}
