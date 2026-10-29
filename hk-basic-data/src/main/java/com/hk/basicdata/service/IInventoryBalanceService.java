package com.hk.basicdata.service;

import com.hk.basicdata.domain.InventoryBalance;
import com.hk.basicdata.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.domain.vo.InventoryBalanceVO;
import com.baomidou.mybatisplus.extension.service.IService;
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
     * 校验关联及唯一性后保存库存余额。
     *
     * @param dto 待保存数据
     * @param update 是否修改
     * @return 保存结果
     */
    boolean saveInventoryBalance(InventoryBalanceDTO dto, boolean update);
}


