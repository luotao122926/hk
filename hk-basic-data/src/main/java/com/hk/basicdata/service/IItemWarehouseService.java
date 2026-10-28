package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.ItemWarehouse;
import com.hk.basicdata.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.domain.vo.ItemWarehouseVO;

import java.util.List;

/**
 * 物料仓库关系业务接口。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
public interface IItemWarehouseService extends IService<ItemWarehouse> {

    /**
     * 根据条件与当前页面权限查询关系列表。
     *
     * @param query 查询条件
     * @return 物料仓库关系
     */
    List<ItemWarehouseVO> selectItemWarehouseList(ItemWarehouseDTO query);

    /**
     * 校验物料、仓库关联及关系唯一性，保存关系。
     *
     * @param dto 关系数据
     * @param update 是否修改现有关系
     * @return 是否保存成功
     */
    boolean saveRelation(ItemWarehouseDTO dto, boolean update);
}
