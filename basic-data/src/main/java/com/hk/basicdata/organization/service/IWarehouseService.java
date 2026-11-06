package com.hk.basicdata.organization.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.organization.domain.Warehouse;
import com.hk.basicdata.organization.domain.dto.WarehouseDTO;
import com.hk.basicdata.organization.domain.vo.WarehouseVO;

import java.util.List;

/**
 * 仓库信息服务。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
public interface IWarehouseService extends IService<Warehouse> {

    /**
     * 根据条件查询仓库列表。
     *
     * @param query 查询条件
     * @return 仓库信息列表
     */
    List<WarehouseVO> selectWarehouseList(WarehouseDTO query);

    /**
     * 仅根据仓库代码校验唯一性，不排除当前记录。
     *
     * @param warehouseCode 仓库代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkWarehouseCodeUnique(String warehouseCode);

    /**
     * 校验并补全所属组织信息。
     *
     * @param warehouse 仓库信息
     */
    void normalizeOrganization(Warehouse warehouse);

    /**
     * 批量删除仓库信息。
     *
     * @param ids 仓库标识数组
     * @return 删除的数据量
     */
    int deleteWarehouseByIds(Long[] ids);
}
