package com.hk.basicdata.inventory.mapper;

import com.hk.basicdata.inventory.domain.WipInventory;
import com.hk.basicdata.inventory.domain.dto.WipInventoryDTO;
import com.hk.basicdata.inventory.domain.vo.WipInventoryVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 在制库存数据库映射接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface WipInventoryMapper extends BatchMapper<WipInventory> {

    /**
     * 查询在制库存列表，分页由公共上下文处理。
     *
     * @param query 查询条件
     * @return 在制库存列表
     */
    List<WipInventoryVO> selectWipInventoryList(WipInventoryDTO query);
}


