package com.hk.mps.execution.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;
import com.hk.mps.api.domain.dto.OrderExecutionCreateApiDTO;
import com.hk.mps.execution.domain.OrderExecution;
import com.hk.mps.execution.domain.dto.OrderExecutionDTO;
import com.hk.mps.execution.domain.vo.OrderExecutionVO;
import java.util.List;

/**
 * 订单行执行服务契约。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
public interface IOrderExecutionService extends IService<OrderExecution> {

    /**
     * 查询权限范围内的执行记录。
     *
     * @param query 查询条件
     * @return 执行记录
     */
    List<OrderExecutionVO> selectOrderExecutionList(OrderExecutionDTO query);

    /**
     * 新增或修改执行当前态。
     *
     * @param dto 执行数据
     * @param update 是否修改
     * @return 是否成功
     * @throws ServiceException 关联无效、记录越权或字段校验失败时抛出
     */
    boolean saveOrUpdateOrderExecution(OrderExecutionDTO dto, boolean update);

    /**
     * 批量新增执行当前态，批量解析来源并在同一事务中写入。
     *
     * @param rows 新增数据集合
     * @return 新增记录数
     * @throws ServiceException 集合为空、订单行重复、关联无效或字段校验失败时抛出
     */
    StringBuilder insertOrUpdateOrderExecutionBatch(List<OrderExecutionCreateApiDTO> rows);

    /**
     * 删除权限范围内的执行记录。
     *
     * @param id 执行标识
     * @return 是否成功
     * @throws ServiceException 关联无效、记录越权或字段校验失败时抛出
     */
    boolean deleteOrderExecution(Long id);

    /**
     * 根据关联来源校验并填充执行数据，供保存及批量导入复用。
     *
     * @param entity 待保存实体
     * @param original 原记录，新增时为空
     * @param source 来源订单行快照
     * @throws ServiceException 关联无效或业务校验失败时抛出
     */
    void prepareExecution(OrderExecution entity, OrderExecution original, SalesOrderApiVO source);
}
