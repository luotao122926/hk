package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.ItemSpecification;
import com.hk.basicdata.material.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemSpecificationVO;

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
     * @param query 查询条件
     * @return 物料规格列表
     */
    List<ItemSpecificationVO> selectItemSpecificationList(ItemSpecificationDTO query);

    /**
     * 仅根据物料标识、规格校验唯一性，不排除当前记录。
     *
     * @param itemId        物料标识
     * @param specification 规格
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkSpecificationUnique(Long itemId, String specification);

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
