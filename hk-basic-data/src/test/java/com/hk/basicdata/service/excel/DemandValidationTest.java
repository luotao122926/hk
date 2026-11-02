package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.security.utils.DictUtils;
import com.hk.basicdata.convert.CustomerConvert;
import com.hk.basicdata.convert.SalesOrderConvert;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.SalesOrder;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.dto.DemandDTO;
import com.hk.basicdata.domain.dto.SalesOrderDTO;
import com.hk.basicdata.mapper.CustomerMapper;
import com.hk.basicdata.service.ICustomerService;
import com.hk.basicdata.service.ISalesOrderService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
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
     * 客户等级允许自由文本，父类仍校验字段长度、编码必填和默认启用状态，不访问字典。
     */
    @Test
    void validatesCustomerFieldsWithoutGradeDictionary() {
        var persistence = mock(ICustomerService.class);
        CustomerExcelService service = new CustomerExcelService(persistence, Mappers.getMapper(CustomerConvert.class));
        Customer row = new Customer();
        row.setCustomerCode("C001");
        row.setCustomerName("客户");
        row.setCustomerGrade("自定义等级");
        var context = new ImportValidationContext<>(2, false, "admin", List.of(row));
        try (var dictionaries = mockStatic(DictUtils.class);
             var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            List<String> errors = new ArrayList<>();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertTrue(errors.isEmpty(), errors.toString());
            assertEquals("0", row.getStatus());
            row.setCustomerGrade("X".repeat(11));
            row.setCustomerCode("");
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertFalse(errors.isEmpty());
            dictionaries.verifyNoInteractions();
            verifyNoInteractions(persistence);
        }
    }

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
        ISalesOrderService service = mock(ISalesOrderService.class);
        SalesOrderExcelService excel = new SalesOrderExcelService(service, Mappers.getMapper(SalesOrderConvert.class));
        CustomerMapper customers = mock(CustomerMapper.class);
        when(service.list(any(Wrapper.class))).thenReturn(List.of());
        when(customers.selectList(any(Wrapper.class))).thenReturn(List.of());
        ReflectionTestUtils.setField(excel, "customerMapper", customers);
        List<SalesOrder> rows = IntStream.range(0, 501).mapToObj(index -> {
            SalesOrder row = new SalesOrder();
            row.setOrderLineId("SO" + index);
            row.setCustomerCode("C" + index);
            return row;
        }).toList();
        excel.prepareValidation(new ImportValidationContext<>(0, true, "admin", rows));
        verify(service, times(2)).list(any(Wrapper.class));
        verify(customers, times(2)).selectList(any(Wrapper.class));
    }

    /**
     * 校验停用客户禁止新引用，历史原引用允许更新，且逐行校验不访问数据库。
     */
    @Test
    void rejectsDisabledCustomerForNewReferencesOnly() {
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
        SalesOrderExcelService excel = new SalesOrderExcelService(service, Mappers.getMapper(SalesOrderConvert.class));
        ReflectionTestUtils.setField(excel, "customerMapper", mapper);

        var validationData = new ImportValidationContext<>(0, true, "admin", List.of(row));
        excel.prepareValidation(validationData);
        clearInvocations(service, mapper);
        List<String> errors = new ArrayList<>();
        var update = new ImportValidationContext<>(1, true, "admin", List.of(row), validationData);
        excel.validateForeignKey(row, update, errors);
        ReflectionTestUtils.invokeMethod(excel, "validateUniqueness", row, update, errors);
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
