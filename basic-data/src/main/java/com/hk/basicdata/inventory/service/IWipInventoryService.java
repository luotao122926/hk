package com.hk.basicdata.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.inventory.domain.WipInventory;
import com.hk.basicdata.inventory.domain.dto.WipInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.WipInventoryVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 在制库存业务接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface IWipInventoryService extends IService<WipInventory> {

    /**
     * 查询权限范围内的在制库存。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<WipInventoryVO> selectWipInventoryList(WipInventoryDTO query);

    /**
     * 校验并新增在制库存。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertWipInventory(WipInventoryDTO dto);

    /**
     * 校验并更新在制库存。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateWipInventory(WipInventoryDTO dto);
}


