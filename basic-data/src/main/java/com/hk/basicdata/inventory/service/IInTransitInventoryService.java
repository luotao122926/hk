package com.hk.basicdata.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.inventory.domain.InTransitInventory;
import com.hk.basicdata.inventory.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.InTransitInventoryVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 在途库存业务接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface IInTransitInventoryService extends IService<InTransitInventory> {

    /**
     * 查询权限范围内的在途库存。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<InTransitInventoryVO> selectInTransitInventoryList(InTransitInventoryDTO query);

    /**
     * 校验并新增在途库存。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertInTransitInventory(InTransitInventoryDTO dto);

    /**
     * 校验并更新在途库存。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateInTransitInventory(InTransitInventoryDTO dto);
}


