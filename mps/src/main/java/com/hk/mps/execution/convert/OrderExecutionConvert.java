package com.hk.mps.execution.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.mps.api.domain.dto.OrderExecutionCreateApiDTO;
import com.hk.mps.execution.domain.OrderExecution;
import com.hk.mps.execution.domain.dto.OrderExecutionDTO;
import com.hk.mps.execution.domain.vo.OrderExecutionVO;
import com.hk.mps.execution.domain.excel.OrderExecutionExcel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 订单行执行模型转换器。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface OrderExecutionConvert extends BaseConvert<OrderExecution, OrderExecutionDTO, OrderExecutionVO> {

    /**
     * 将新增契约转换为持久化对象，关联快照由业务服务回填。
     *
     * @param source 新增执行事实
     * @return 待校验的持久化对象
     */
    OrderExecution fromCreateDTO(OrderExecutionCreateApiDTO source);

    /**
     * 将导入业务字段转换为持久化对象。
     *
     * @param source 导入模型
     * @return 持久化对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createBy", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateBy", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    OrderExecution fromExcel(OrderExecutionExcel source);

    /**
     * 将持久化对象转换为导出模型。
     *
     * @param source 持久化对象
     * @return 导出模型
     */
    OrderExecutionExcel toExcel(OrderExecution source);

    /**
     * 转换 Excel 模型中的单值条件，日期范围仅由查询 DTO 承接。
     *
     * @param source 导出条件
     * @return 查询条件
     */
    OrderExecutionDTO excelQuery(OrderExecutionExcel source);
}
