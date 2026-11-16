package com.hk.basicdata.demand.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.demand.convert.SalesOrderConvert;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.demand.domain.SalesOrder;
import com.hk.basicdata.demand.domain.excel.SalesOrderExcel;
import com.hk.basicdata.customer.mapper.CustomerMapper;
import com.hk.basicdata.demand.service.ISalesOrderService;
import com.hk.common.core.excel.importer.model.ImportResult;
import com.hk.common.core.excel.importer.service.ImportLogService;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证订单行联合唯一性、批次优先级一致性及已有订单更新规则。
 *
 * @author hk
 * @date 2026-11-04 11:00:00
 */
class SalesOrderExcelServiceTest {

    private ISalesOrderService orderService;

    private CustomerMapper customerMapper;

    private SalesOrderExcelService excelService;

    /**
     * 当前测试的字段约束校验工厂。
     */
    private ValidatorFactory validatorFactory;

    /**
     * 配置真实字段校验和转换器，数据库访问使用可计数的替身。
     */
    @BeforeEach
    void prepare() {
        orderService = mock(ISalesOrderService.class);
        customerMapper = mock(CustomerMapper.class);
        excelService = new SalesOrderExcelService(orderService, Mappers.getMapper(SalesOrderConvert.class));
        validatorFactory = Validation.buildDefaultValidatorFactory();
        ReflectionTestUtils.setField(excelService, "validator", validatorFactory.getValidator());
        ReflectionTestUtils.setField(excelService, "customerMapper", customerMapper);
        ReflectionTestUtils.setField(excelService, "importLogService", mock(ImportLogService.class));
        Customer customer = new Customer();
        customer.setId(10L);
        customer.setCustomerCode("C001");
        customer.setCustomerName("测试客户");
        customer.setStatus("0");
        when(customerMapper.selectList(any(Wrapper.class))).thenReturn(List.of(customer));
        when(orderService.list(any(Wrapper.class))).thenReturn(List.of());
    }

    /**
     * 释放当前测试创建的校验资源。
     */
    @AfterEach
    void closeValidator() {
        validatorFactory.close();
    }

    /**
     * 同一订单的不同订单行可以导入，批量预加载不会因行数增加而逐行查询数据库。
     */
    @Test
    void acceptsDifferentLinesWithSamePriorityWithoutPerRowQueries() {
        ImportResult result = excelService.importData(List.of(row("SO1", "10", 2), row("SO1", "20", 2)), false, "test");
        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getErrorCount());
        verify(orderService, times(1)).list(any(Wrapper.class));
        verify(customerMapper, times(1)).selectList(any(Wrapper.class));
        verify(orderService).saveBatch(argThat(values -> values.size() == 2));
    }

    /**
     * 同批次订单优先级冲突时，该订单的所有导入行均被拒绝。
     */
    @Test
    void rejectsEveryLineOfConflictingOrderWithinBatch() {
        ImportResult result = excelService.importData(List.of(row("SO1", "10", 1), row("SO1", "20", 2)), false, "test");
        assertEquals(0, result.getSuccessCount());
        assertEquals(2, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("本批次优先级不一致"));
        verify(orderService, never()).saveBatch(anyCollection());
    }

    /**
     * 新订单行必须与数据库中同订单编码的已有优先级一致。
     */
    @Test
    void rejectsPriorityDifferentFromStoredOrder() {
        when(orderService.list(any(Wrapper.class))).thenReturn(List.of(stored(100L, "10", 1)));
        ImportResult result = excelService.importData(List.of(row("SO1", "20", 2)), false, "test");
        assertEquals(1, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("与数据库已有订单行不一致"));
        verify(orderService, never()).saveBatch(anyCollection());
    }

    /**
     * 同订单同一行号属于重复，未开启更新时不会覆盖原数据。
     */
    @Test
    void rejectsExistingCompositeKeyWhenUpdatesAreDisabled() {
        when(orderService.list(any(Wrapper.class))).thenReturn(List.of(stored(100L, "10", 1)));
        ImportResult result = excelService.importData(List.of(row("SO1", "10", 1)), false, "test");
        assertEquals(1, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("订单编码与订单行号已存在"));
    }

    /**
     * 更新只按订单编码和行号匹配对应主键，不会覆盖同订单的另一行。
     */
    @Test
    void updatesOnlyTheMatchingLine() {
        when(orderService.list(any(Wrapper.class))).thenReturn(List.of(stored(100L, "10", 1), stored(101L, "20", 1)));
        ImportResult result = excelService.importData(List.of(row("SO1", "20", 1)), true, "test");
        assertEquals(1, result.getSuccessCount());
        verify(orderService).updateBatchById(argThat(values -> values.size() == 1 && values.iterator().next().getId().equals(101L)));
        verify(orderService, never()).saveBatch(anyCollection());
    }

    /**
     * 同一订单只有当前一行时允许更新优先级。
     */
    @Test
    void allowsChangingPriorityOfSingleStoredLine() {
        when(orderService.list(any(Wrapper.class))).thenReturn(List.of(stored(100L, "10", 1)));
        ImportResult result = excelService.importData(List.of(row("SO1", "10", 3)), true, "test");
        assertEquals(1, result.getSuccessCount());
        verify(orderService).updateBatchById(anyCollection());
    }

    /**
     * 存在其他订单行时不能只修改当前行使优先级与其他行不同。
     */
    @Test
    void rejectsChangingPriorityAwayFromOtherStoredLines() {
        when(orderService.list(any(Wrapper.class))).thenReturn(List.of(stored(100L, "10", 1), stored(101L, "20", 1)));
        ImportResult result = excelService.importData(List.of(row("SO1", "10", 3)), true, "test");
        assertEquals(1, result.getErrorCount());
        verify(orderService, never()).updateBatchById(anyCollection());
    }

    /**
     * 空优先级只与空值一致，不能与已指定的优先级混用。
     */
    @Test
    void treatsMissingPriorityConsistently() {
        ImportResult conflict = excelService.importData(List.of(row("SO1", "10", null), row("SO1", "20", 1)), false, "test");
        assertEquals(2, conflict.getErrorCount());
        ImportResult allowed = excelService.importData(List.of(row("SO1", "10", null), row("SO1", "20", null)), false, "test");
        assertEquals(2, allowed.getSuccessCount());
    }

    /**
     * 订单行号必须填写并遵守长度限制，导入复用请求对象的字段约束。
     */
    @Test
    void validatesRequiredLineNumberAndMaximumLength() {
        ImportResult result = excelService.importData(List.of(row("SO1", " ", 1), row("SO2", "1".repeat(21), 1)), false, "test");
        assertEquals(2, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("订单行号不能为空"));
        assertTrue(result.getErrorLog().contains("订单行号不能超过20个字符"));
    }

    /**
     * 批内相同联合键仅首行可保存，不同订单的同一行号互不冲突。
     */
    @Test
    void checksCompositeUniquenessAcrossTheBatch() {
        ImportResult result = excelService.importData(List.of(row("SO1", "10", 1), row("SO1", "10", 1), row("SO2", "10", 1)), false, "test");
        assertEquals(2, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("首次出现于第2行"));
    }

    /**
     * 创建完整合法的导入模型。
     *
     * @param code 订单编码
     * @param line 订单行号
     * @param priority 优先级
     * @return 导入模型
     */
    private SalesOrderExcel row(String code, String line, Integer priority) {
        SalesOrderExcel row = new SalesOrderExcel();
        row.setOrderCode(code);
        row.setOrderLineNo(line);
        row.setCustomerCode("C001");
        row.setPlanUnitId(1L);
        row.setOrderQty(BigDecimal.ONE);
        row.setDeliveryDate(new Date());
        row.setPriority(priority);
        row.setStatus("0");
        return row;
    }

    /**
     * 创建数据库已有订单行快照。
     *
     * @param id 技术主键
     * @param line 订单行号
     * @param priority 优先级
     * @return 已有订单行
     */
    private SalesOrder stored(Long id, String line, Integer priority) {
        SalesOrder row = new SalesOrder();
        row.setId(id);
        row.setOrderCode("SO1");
        row.setOrderLineNo(line);
        row.setCustomerId(10L);
        row.setPriority(priority);
        return row;
    }
}
