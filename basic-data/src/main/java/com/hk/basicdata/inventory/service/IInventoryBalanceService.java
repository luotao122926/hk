package com.hk.basicdata.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.inventory.domain.InventoryBalance;
import com.hk.basicdata.inventory.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.inventory.domain.vo.InventoryBalanceVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 库存余额业务接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface IInventoryBalanceService extends IService<InventoryBalance> {

    /**
     * 查询权限范围内的库存余额。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<InventoryBalanceVO> selectInventoryBalanceList(InventoryBalanceDTO query);

    /**
     * 校验并新增库存余额。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertInventoryBalance(InventoryBalanceDTO dto);

    /**
     * 校验并更新库存余额。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateInventoryBalance(InventoryBalanceDTO dto);
}


