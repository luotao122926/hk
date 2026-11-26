package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.vo.ItemVO;

import java.util.List;
import com.hk.basicdata.api.domain.dto.ItemSnapshotQueryApiDTO;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;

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
    List<ItemVO> selectItemList(ItemDTO query);

    /**
     * 查询全部可选物料。
     *
     * @return 物料主数据列表
     */
    List<ItemVO> selectItemOptions();

    /**
     * 仅根据物料代码校验唯一性，不排除当前记录。
     *
     * @param itemCode 物料代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkItemCodeUnique(String itemCode);

    /**
     * 校验计量单位字典引用有效性。
     *
     * @param dto 物料主数据
     */
    void validateReferences(ItemDTO dto);

    /**
     * 批量删除物料主数据。
     *
     * @param ids 物料标识数组
     * @return 删除的数据量
     */
    int deleteItemByIds(Long[] ids);

    /**
     * 批量读取明确指定的物料快照，空请求返回空集合。
     *
     * @param query 有限的物料编码集合
     * @return 关联快照集合
     */
    List<ItemSnapshotApiVO> selectItemSnapshots(ItemSnapshotQueryApiDTO query);
}
