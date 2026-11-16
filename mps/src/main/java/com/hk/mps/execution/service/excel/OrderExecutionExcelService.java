package com.hk.mps.execution.service.excel;

import com.hk.basicdata.api.BasicDataFeign;
import com.hk.basicdata.api.domain.dto.SalesOrderQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.mps.execution.convert.OrderExecutionConvert;
import com.hk.mps.execution.domain.OrderExecution;
import com.hk.mps.execution.domain.dto.OrderExecutionDTO;
import com.hk.mps.execution.domain.excel.OrderExecutionExcel;
import com.hk.mps.execution.service.IOrderExecutionService;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * 订单行执行导入导出，批次预加载关联及已有记录，不逐行查库。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Service
public class OrderExecutionExcelService extends AbstractExcelService<OrderExecutionExcel, OrderExecution> {

    private final IOrderExecutionService executionService;
    private final OrderExecutionConvert convert;
    private final BasicDataFeign basicDataService;

    /**
     * 注册导入导出策略与业务协作对象。
     *
     * @param executionService 执行服务
     * @param convert 模型转换器
     * @param basicDataService 基础数据远程服务
     */
    public OrderExecutionExcelService(IOrderExecutionService executionService, OrderExecutionConvert convert,
                                      BasicDataFeign basicDataService) {
        super(executionService, "orderExecution", "订单行执行");
        this.executionService = executionService;
        this.convert = convert;
        this.basicDataService = basicDataService;
    }

    /**
     * 转换导入模型。
     *
     * @param source 导入数据
     * @return 执行实体
     */
    @Override
    protected OrderExecution convertToPersistence(OrderExecutionExcel source) {
        return convert.fromExcel(source);
    }

    /**
     * 转换导出模型。
     *
     * @param source 执行实体
     * @return 导出数据
     */
    @Override
    protected OrderExecutionExcel convertToExcel(OrderExecution source) {
        return convert.toExcel(source);
    }

    /**
     * 按 Excel 模型中的单值条件导出，日期范围由独立查询 DTO 承接。
     *
     * @param query 导出条件
     * @return 导出数据
     */
    @Override
    public List<OrderExecutionExcel> selectExportData(OrderExecutionExcel query) {
        return selectExportDataByQuery(convert.excelQuery(query));
    }

    /**
     * 声明公共导出入口的独立查询类型。
     *
     * @return 订单行执行查询 DTO 类型
     */
    @Override
    public Class<OrderExecutionDTO> getQueryClass() {
        return OrderExecutionDTO.class;
    }

    /**
     * 使用查询 DTO 保留日期范围，再转换为纯 Excel 输出模型。
     *
     * @param query 已绑定的查询 DTO
     * @return 数据权限范围内的导出数据
     */
    @Override
    public List<OrderExecutionExcel> selectExportDataByQuery(Object query) {
        return executionService.selectOrderExecutionList((OrderExecutionDTO) query).stream()
                .map(convert::toEntityFromVo).map(convert::toExcel).toList();
    }

    /**
     * 查询权限范围内的导出实体。
     *
     * @param query 查询条件
     * @return 实体集合
     */
    @Override
    protected List<OrderExecution> selectPersistenceData(OrderExecution query) {
        return convert.toEntityListFromVoList(executionService.selectOrderExecutionList(convert.toDto(query)));
    }

    /**
     * 按订单行标识通过 Feign 加载销售订单来源，再加载可修改的已有执行态。
     *
     * @param context 当前批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<OrderExecution> context) {
        Set<String> orderLineCodeList = new LinkedHashSet<>();
        for (OrderExecution row : context.dataList()) {
            if (row != null && row.getOrderLineNo() != null) {
                orderLineCodeList.add(row.getOrderLineNo());
            }
        }
        Map<String, SalesOrderApiVO> sources = context.getCache(ImportValidationContext.SOURCES, SalesOrderApiVO.class);
        List<SalesOrderApiVO> references = BatchQueryUtils.query(orderLineCodeList, batch -> {
            SalesOrderQueryApiDTO query = new SalesOrderQueryApiDTO();
            query.setOrderCodeList(batch);
            var response = basicDataService.selectSalesOrderList(query);
            if (response == null || response.getCode() != 200 || response.getData() == null) {
                throw new ServiceException("加载订单行关联失败，未执行导入");
            }
            return response.getData();
        });
        List<Long> orderLineIdList = new ArrayList<>();
        for (SalesOrderApiVO source : references) {
            orderLineIdList.add(source.getId());
            sources.put(String.valueOf(source.getId()), source);
        }
        Map<String, OrderExecution> existing = context.getCache(ImportValidationContext.EXISTING, OrderExecution.class);
        BatchQueryUtils.query(orderLineIdList, batch -> {
            OrderExecutionDTO query = new OrderExecutionDTO();
            query.setOrderLineIds(batch);
            return executionService.selectOrderExecutionList(query);
        }).forEach(row -> existing.put(String.valueOf(row.getOrderLineId()), convert.toEntityFromVo(row)));
    }

    /**
     * 按来源订单行标识检查批内重复。
     *
     * @param item 当前行
     * @param context 批次上下文
     * @return 业务唯一键
     */
    @Override
    protected Object getBatchUniqueValue(OrderExecution item, ImportValidationContext<OrderExecution> context) {
        return item.getOrderLineId();
    }

    /**
     * 获取批内重复提示字段。
     *
     * @return 提示字段
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "订单行ID";
    }

    /**
     * 仅读取 Feign 预加载的销售订单缓存，回填快照和默认值。
     *
     * @param item 当前行
     * @param context 批次上下文
     * @param errors 错误集合
     */
    @Override
    protected void validateForeignKey(OrderExecution item, ImportValidationContext<OrderExecution> context, List<String> errors) {
        var source = context.getCache(ImportValidationContext.SOURCES, SalesOrderApiVO.class)
                .get(String.valueOf(item.getOrderLineId()));
        var original = source == null ? null : context.getCache(ImportValidationContext.EXISTING, OrderExecution.class)
                .get(String.valueOf(source.getId()));
        try {
            executionService.prepareExecution(item, original, source);
        } catch (ServiceException ex) {
            errors.add(ex.getMessage());
        }
    }

    /**
     * 检查一行一个当前态，允许覆盖时回填已有执行主键。
     *
     * @param item 当前行
     * @param context 批次上下文
     * @param errors 错误集合
     */
    @Override
    protected void validateUniqueness(OrderExecution item, ImportValidationContext<OrderExecution> context, List<String> errors) {
        var original = context.getCache(ImportValidationContext.EXISTING, OrderExecution.class)
                .get(String.valueOf(item.getOrderLineId()));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("该订单行已有执行记录");
            }
        }
    }

}
