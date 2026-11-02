package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.InventoryBalance;
import com.hk.basicdata.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.domain.vo.InventoryBalanceVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 库存余额数据库映射接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface InventoryBalanceMapper extends BatchMapper<InventoryBalance> {

    /**
     * 查询库存余额列表，分页由公共上下文处理。
     *
     * @param query 查询条件
     * @return 库存余额列表
     */
    List<InventoryBalanceVO> selectInventoryBalanceList(InventoryBalanceDTO query);
}


