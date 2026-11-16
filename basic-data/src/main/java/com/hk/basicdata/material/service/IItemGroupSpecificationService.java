package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.ItemGroupSpecification;
import com.hk.basicdata.material.domain.dto.ItemGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemGroupSpecificationVO;

import java.util.List;

/**
 * 物料组规格服务。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
public interface IItemGroupSpecificationService extends IService<ItemGroupSpecification> {

    /**
     * 根据条件查询物料组规格列表。
     *
     * @param query 查询条件
     * @return 物料组规格列表
     */
    List<ItemGroupSpecificationVO> selectItemGroupSpecificationList(
            ItemGroupSpecificationDTO query);

    /**
     * 仅根据物料组标识、规格校验唯一性，不排除当前记录。
     *
     * @param itemGroupId 物料组标识
     * @param specification  规格
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkSpecificationUnique(Long itemGroupId, String specification);

    /**
     * 校验并补全物料组信息。
     *
     * @param itemGroupSpecification 物料组规格
     */
    void normalizeItemFamily(ItemGroupSpecification itemGroupSpecification);

    /**
     * 批量删除物料组规格。
     *
     * @param ids 物料组规格标识数组
     * @return 删除的数据量
     */
    int deleteItemGroupSpecificationByIds(Long[] ids);
}
