package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.ResourceConvert;
import com.hk.basicdata.convert.ResourcePoolConvert;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.IResourcePoolService;
import com.hk.basicdata.service.IResourceService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 资源导入批量预取、快照与更新识别测试。
 *
 * @author hk
 * @date 2026-10-28 17:00:00
 */
class ResourceImportTest {

    /**
     * 验证资源池编码更新、批次重复、关联失效与枚举约束。
     */
    @Test
    void validatesResourcePoolImport() {
        var reference = mock(PlanLocationMapper.class);
        var persistence = mock(IResourcePoolService.class);
        var source = new PlanLocation();
        source.setId(1L);
        source.setPlanLocationCode("REF");
        source.setLocationName("来源名称");
        var original = new ResourcePool();
        original.setId(2L);
        original.setPoolCode("CODE");
        when(reference.selectList(any())).thenReturn(List.of(source));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(original));
        var service = new ResourcePoolExcelService();
        ReflectionTestUtils.setField(service, "planLocationMapper", reference);
        ReflectionTestUtils.setField(service, "resourcePoolService", persistence);
        ReflectionTestUtils.setField(service, "resourcePoolConvert", Mappers.getMapper(ResourcePoolConvert.class));
        var row = new ResourcePool();
        row.setPoolCode("code");
        row.setPoolName("名称");
        row.setPoolType("EQUIPMENT_GROUP");
        row.setPlanLocationCode("ref");
        row.setPlanLocationName("伪造名称");
        var data = List.of(row);
        var validationData = new ValidationData<PlanLocation, Long, Void, Void>();
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            service.prepareValidation(data, true, "admin", validationData);
            var context = new ImportValidationContext<>(2, true, "admin", data, validationData);
            var errors = new ArrayList<String>();
            service.validateFieldLegal(row, context, errors);
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            service.validateUniqueness(row, context, errors);
            assertTrue(errors.isEmpty(), errors.toString());
            assertEquals(2L, row.getId());
            assertEquals(1L, row.getPlanLocationId());
            assertEquals("REF", row.getPlanLocationCode());
            assertEquals("来源名称", row.getPlanLocationName());
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            assertFalse(errors.isEmpty());
            errors.clear();
            row.setPlanLocationCode("MISSING");
            row.setPoolType("UNKNOWN");
            service.validateFieldLegal(row, context, errors);
            assertTrue(errors.stream().anyMatch(message -> message.contains("不存在")));
            assertTrue(errors.stream().anyMatch(message -> message.contains("类型")));
            verify(reference).selectList(any());
            verify(persistence).list(any(Wrapper.class));
            verifyNoMoreInteractions(reference, persistence);
        }
    }

    /**
     * 验证资源编码更新、批次重复、关联失效与枚举约束。
     */
    @Test
    void validatesResourceImport() {
        var reference = mock(ResourcePoolMapper.class);
        var persistence = mock(IResourceService.class);
        var source = new ResourcePool();
        source.setId(1L);
        source.setPoolCode("REF");
        source.setPoolName("来源名称");
        var original = new Resource();
        original.setId(2L);
        original.setResourceCode("CODE");
        when(reference.selectList(any())).thenReturn(List.of(source));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(original));
        var service = new ResourceExcelService();
        ReflectionTestUtils.setField(service, "poolMapper", reference);
        ReflectionTestUtils.setField(service, "resourceService", persistence);
        ReflectionTestUtils.setField(service, "resourceConvert", Mappers.getMapper(ResourceConvert.class));
        var row = new Resource();
        row.setResourceCode("code");
        row.setResourceName("名称");
        row.setResourceType("EQUIPMENT");
        row.setPoolCode("ref");
        row.setPoolName("伪造名称");
        var data = List.of(row);
        var validationData = new ValidationData<ResourcePool, Long, Void, Void>();
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            service.prepareValidation(data, true, "admin", validationData);
            var context = new ImportValidationContext<>(2, true, "admin", data, validationData);
            var errors = new ArrayList<String>();
            service.validateFieldLegal(row, context, errors);
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            service.validateUniqueness(row, context, errors);
            assertTrue(errors.isEmpty(), errors.toString());
            assertEquals(2L, row.getId());
            assertEquals(1L, row.getPoolId());
            assertEquals("REF", row.getPoolCode());
            assertEquals("来源名称", row.getPoolName());
            ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
            assertFalse(errors.isEmpty());
            errors.clear();
            row.setPoolCode("MISSING");
            row.setResourceType("UNKNOWN");
            service.validateFieldLegal(row, context, errors);
            assertTrue(errors.stream().anyMatch(message -> message.contains("不存在")));
            assertTrue(errors.stream().anyMatch(message -> message.contains("类型")));
            verify(reference).selectList(any());
            verify(persistence).list(any(Wrapper.class));
            verifyNoMoreInteractions(reference, persistence);
        }
    }
}
