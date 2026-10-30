package com.hk.basicdata.service;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.SalesOrderConvert;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.SalesOrder;
import com.hk.basicdata.domain.dto.SalesOrderDTO;
import com.hk.basicdata.mapper.CustomerMapper;
import com.hk.basicdata.service.impl.SalesOrderServiceImpl;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 订单新增更新拆分后的停用客户、编号及审计字段回归测试。
 *
 * @author hk
 * @date 2026-10-29 11:00:00
 */
class DemandServiceSaveSplitTest {

    /**
     * 停用客户不允许新增引用，历史订单更新保留原编号及创建信息。
     */
    @Test
    void preservesHistoricalReferencesAndRejectsNewDisabledCustomerReferences() {
        try (var factory = Validation.buildDefaultValidatorFactory();
             var security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getUsername).thenReturn("admin");
            CustomerMapper customers = mock(CustomerMapper.class);
            Customer customer = new Customer();
            customer.setId(2L);
            customer.setCustomerCode("CUSTOMER");
            customer.setCustomerName("客户");
            customer.setStatus("1");
            when(customers.selectOne(any())).thenReturn(customer);
            SalesOrderServiceImpl service = spy(new SalesOrderServiceImpl());
            ReflectionTestUtils.setField(service, "salesOrderConvert", Mappers.getMapper(SalesOrderConvert.class));
            ReflectionTestUtils.setField(service, "customerMapper", customers);
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            doReturn(0L).when(service).count(any());
            SalesOrderDTO dto = new SalesOrderDTO();
            dto.setCustomerCode("CUSTOMER");
            dto.setPlanUnitId(1L);
            dto.setOrderQty(BigDecimal.ONE);
            dto.setDeliveryDate(new Date());
            assertThrows(ServiceException.class, () -> service.insertSalesOrder(dto));
            verify(service, never()).save(any(SalesOrder.class));

            SalesOrder original = new SalesOrder();
            original.setId(3L);
            original.setCustomerId(2L);
            original.setOrderLineId("ORDER");
            original.setStatus("1");
            original.setCreateBy("creator");
            original.setCreateTime(new Date(1000));
            doReturn(original).when(service).getById(3L);
            doReturn(true).when(service).updateById(any(SalesOrder.class));
            clearInvocations(service);
            dto.setId(3L);
            assertTrue(service.updateSalesOrder(dto));
            ArgumentCaptor<SalesOrder> updated = ArgumentCaptor.forClass(SalesOrder.class);
            verify(service).updateById(updated.capture());
            SalesOrder row = updated.getValue();
            assertEquals(3L, row.getId());
            assertEquals("ORDER", row.getOrderLineId());
            assertEquals("1", row.getStatus());
            assertEquals("creator", row.getCreateBy());
            assertEquals(original.getCreateTime(), row.getCreateTime());
            assertEquals("admin", row.getUpdateBy());
            assertEquals("客户", row.getCustomerName());
            verify(service, never()).count(any());
            verify(service, never()).save(any(SalesOrder.class));
        }
    }
}
