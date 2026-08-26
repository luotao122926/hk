package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.dto.ItemDTO;

import java.util.List;

/**
 * 物料主数据服务。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
public interface IItemService extends IService<Item> {

    /**
     * 根据条件查询物料主数据列表。
     *
     * @param query 查询条件
     * @return 物料主数据列表
     */
    List<Item> selectItemList(ItemDTO query);

    /**
     * 查询全部可选物料。
     *
     * @return 物料主数据列表
     */
    List<Item> selectItemOptions();

    /**
     * 校验物料代码是否唯一。
     *
     * @param item 物料主数据
     * @return 唯一时返回 true
     */
    boolean checkMaterialCodeUnique(Item item);

    /**
     * 校验并补全产品组信息。
     *
     * @param item 物料主数据
     */
    void normalizeProductGroup(Item item);

    /**
     * 批量删除物料主数据。
     *
     * @param ids 物料标识数组
     * @return 删除的数据量
     */
    int deleteItemByIds(Long[] ids);
}
