package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.Warehouse;

import java.util.List;

/**
 * 仓库信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
public interface WarehouseMapper extends BaseMapper<Warehouse> {

    /**
     * 根据条件查询仓库列表。
     *
     * @param warehouse 查询条件
     * @return 仓库信息列表
     */
    List<Warehouse> selectWarehouseList(Warehouse warehouse);

    /**
     * 根据仓库代码查询仓库信息。
     *
     * @param warehouseCode 仓库代码
     * @return 仓库信息，不存在时返回空
     */
    Warehouse selectByWarehouseCode(String warehouseCode);
}
