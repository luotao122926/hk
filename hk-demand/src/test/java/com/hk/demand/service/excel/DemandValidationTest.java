package com.hk.demand.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import com.hk.demand.domain.Customer;
import com.hk.demand.domain.SalesOrder;
import com.hk.demand.domain.dto.CustomerDTO;
import com.hk.demand.domain.dto.DemandDTO;
import com.hk.demand.domain.dto.SalesOrderDTO;
import com.hk.demand.mapper.CustomerMapper;
import com.hk.demand.service.ISalesOrderService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 需求业务参数和导入批量预取测试。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
class DemandValidationTest {

    /**
     * 需求对象的继承状态属性统一使用通用启停编码。
     */
    @Test
    void validatesCommonStatusCodes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            for (var dto : List.of(new CustomerDTO(), new DemandDTO(), new SalesOrderDTO())) {
                dto.setStatus("0");
                assertTrue(validator.validateProperty(dto, "status").isEmpty());
                dto.setStatus("1");
                assertTrue(validator.validateProperty(dto, "status").isEmpty());
                dto.setStatus("2");
                assertFalse(validator.validateProperty(dto, "status").isEmpty());
            }
        }
    }

    /**
     * 验证数值精度、日期区间和中文启用枚举。
     */
    @Test
    void validatesBusinessConstraints() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            SalesOrderDTO order = new SalesOrderDTO();
            order.setCustomerCode("C001");
            order.setPlanUnitId(1L);
            order.setOrderQty(new BigDecimal("1.2345"));
            order.setDeliveryDate(new Date());
            assertTrue(validator.validate(order).isEmpty());
            order.setOrderQty(new BigDecimal("0"));
            order.setPriority(100);
            assertEquals(2, validator.validate(order).size());
            order.setOrderQty(new BigDecimal("1.23456"));
            assertTrue(validator.validate(order).stream().anyMatch(v -> v.getPropertyPath().toString().equals("orderQty")));
            DemandDTO demand = new DemandDTO();
            demand.setPlanUnitId(1L);
            demand.setDemandQty(BigDecimal.ONE);
            demand.setDemandStartDate(new Date(2000));
            demand.setDemandEndDate(new Date(1000));
            assertTrue(validator.validate(demand).stream().anyMatch(v -> v.getMessage().contains("不能晚于")));
            CustomerDTO customer = new CustomerDTO();
            customer.setCustomerCode("C001");
            customer.setCustomerName("客户");
            customer.setStatus("0");
            assertTrue(validator.validate(customer).isEmpty());
            customer.setStatus("YES");
            assertFalse(validator.validate(customer).isEmpty());
        }
    }

    /**
     * 超过五百行时分批预取，防止逐行查询数据库。
     */
    @Test
    void preloadsImportReferencesInBatches() {
        SalesOrderExcelService excel = new SalesOrderExcelService();
        ISalesOrderService service = mock(ISalesOrderService.class);
        CustomerMapper customers = mock(CustomerMapper.class);
        when(service.list(any(Wrapper.class))).thenReturn(List.of());
        when(customers.selectList(any(Wrapper.class))).thenReturn(List.of());
        ReflectionTestUtils.setField(excel, "salesOrderService", service);
        ReflectionTestUtils.setField(excel, "customerMapper", customers);
        List<SalesOrder> rows = IntStream.range(0, 501).mapToObj(index -> {
            SalesOrder row = new SalesOrder();
            row.setOrderLineId("SO" + index);
            row.setCustomerCode("C" + index);
            return row;
        }).toList();
        excel.prepareValidation(rows, true, "admin", new ValidationData<Customer, SalesOrder, Void, Void>());
        verify(service, times(2)).list(any(Wrapper.class));
        verify(customers, times(2)).selectList(any(Wrapper.class));
    }

    /**
     * 校验停用客户禁止新引用，历史原引用允许更新，且逐行校验不访问数据库。
     */
    @Test
    void rejectsDisabledCustomerForNewReferencesOnly() {
        SalesOrderExcelService excel = new SalesOrderExcelService();
        ISalesOrderService service = mock(ISalesOrderService.class);
        CustomerMapper mapper = mock(CustomerMapper.class);
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerCode("C001");
        customer.setCustomerName("客户");
        customer.setStatus("1");
        SalesOrder original = new SalesOrder();
        original.setId(8L);
        original.setOrderLineId("SO001");
        original.setCustomerId(1L);
        original.setCustomerCode("C001");
        SalesOrder row = new SalesOrder();
        row.setOrderLineId("SO001");
        row.setCustomerCode("C001");
        when(service.list(any(Wrapper.class))).thenReturn(List.of(original));
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(customer));
        ReflectionTestUtils.setField(excel, "salesOrderService", service);
        ReflectionTestUtils.setField(excel, "customerMapper", mapper);
        var validationData = new ValidationData<Customer, SalesOrder, Void, Void>();
        excel.prepareValidation(List.of(row), true, "admin", validationData);
        clearInvocations(service, mapper);
        List<String> errors = new ArrayList<>();
        var update = new ImportValidationContext<>(1, true, "admin", List.of(row), validationData);
        excel.validateForeignKey(row, update, errors);
        excel.validateUniqueness(row, update, errors);
        assertTrue(errors.isEmpty());
        assertEquals(8L, row.getId());
        assertEquals(1L, row.getCustomerId());
        assertEquals("客户", row.getCustomerName());
        var insert = new ImportValidationContext<>(1, false, "admin", List.of(row), validationData);
        excel.validateForeignKey(row, insert, errors);
        assertTrue(errors.stream().anyMatch(message -> message.contains("停用客户")));
        row.setCustomerCode("MISSING");
        errors.clear();
        excel.validateForeignKey(row, update, errors);
        assertEquals(List.of("客户编码不存在"), errors);
        verifyNoInteractions(service, mapper);
    }
}
