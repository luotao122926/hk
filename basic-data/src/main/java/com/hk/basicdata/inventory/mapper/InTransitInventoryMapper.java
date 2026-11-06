package com.hk.basicdata.inventory.mapper;

import com.hk.basicdata.inventory.domain.InTransitInventory;
import com.hk.basicdata.inventory.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.InTransitInventoryVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 在途库存数据库映射接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface InTransitInventoryMapper extends BatchMapper<InTransitInventory> {

    /**
     * 查询在途库存列表，分页由公共上下文处理。
     *
     * @param query 查询条件
     * @return 在途库存列表
     */
    List<InTransitInventoryVO> selectInTransitInventoryList(InTransitInventoryDTO query);
}


