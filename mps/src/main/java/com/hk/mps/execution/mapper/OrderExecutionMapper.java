package com.hk.mps.execution.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.mps.execution.domain.OrderExecution;
import com.hk.mps.execution.domain.dto.OrderExecutionDTO;
import com.hk.mps.execution.domain.vo.OrderExecutionVO;
import java.util.List;

/**
 * 订单行执行持久化接口。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
public interface OrderExecutionMapper extends BatchMapper<OrderExecution> {

    /**
     * 按查询条件读取执行数据。
     *
     * @param query 查询条件
     * @return 执行视图集合
     */
    List<OrderExecutionVO> selectOrderExecutionList(OrderExecutionDTO query);
}
