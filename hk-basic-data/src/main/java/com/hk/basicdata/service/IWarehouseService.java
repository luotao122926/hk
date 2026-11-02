package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.WarehouseDTO;
import com.hk.basicdata.domain.vo.WarehouseVO;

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
     * 校验仓库代码是否唯一。
     *
     * @param dto 仓库信息
     * @return 唯一时返回 true
     */
    boolean checkWarehouseCodeUnique(WarehouseDTO dto);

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
