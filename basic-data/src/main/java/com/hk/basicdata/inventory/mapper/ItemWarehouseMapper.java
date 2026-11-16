package com.hk.basicdata.inventory.mapper;

import com.hk.basicdata.inventory.domain.ItemWarehouse;
import com.hk.basicdata.inventory.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.inventory.domain.vo.ItemWarehouseVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 物料仓库关系数据访问接口。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
public interface ItemWarehouseMapper extends BatchMapper<ItemWarehouse> {

    /**
     * 查询物料仓库关系列表，分页由调用方启用。
     *
     * @param query 查询条件
     * @return 物料仓库关系
     */
    List<ItemWarehouseVO> selectItemWarehouseList(ItemWarehouseDTO query);
}
