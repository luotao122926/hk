package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.PoolCapacityBucketConvert;
import com.hk.basicdata.convert.PoolItemMatrixConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.PoolCapacityBucket;
import com.hk.basicdata.domain.PoolItemMatrix;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.dto.PoolCapacityBucketDTO;
import com.hk.basicdata.domain.dto.PoolItemMatrixDTO;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.IPoolCapacityBucketService;
import com.hk.basicdata.service.IPoolItemMatrixService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 消耗矩阵及池产能桶数值约束、批次关联和更新校验测试。
 *
 * @author hk
 * @date 2026-10-29 16:00:00
 */
class PoolPlanningValidationTest {

    /**
     * 验证工时正数、良率范围、四位小数和时桶枚举边界。
     */
    @Test
    void validatesNumericAndGranularityBoundaries() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            PoolItemMatrixDTO matrix = new PoolItemMatrixDTO();
            matrix.setPoolCode("POOL");
            matrix.setItemCode("ITEM");
            matrix.setStdHoursPerUnit(new BigDecimal("0.0001"));
            matrix.setYieldRate(BigDecimal.ONE);
            assertTrue(validator.validate(matrix).isEmpty());
            matrix.setStdHoursPerUnit(BigDecimal.ZERO);
            assertFalse(validator.validate(matrix).isEmpty());
            matrix.setStdHoursPerUnit(BigDecimal.ONE);
            matrix.setYieldRate(new BigDecimal("1.0001"));
            assertFalse(validator.validate(matrix).isEmpty());
            matrix.setYieldRate(new BigDecimal("-0.0001"));
            assertFalse(validator.validate(matrix).isEmpty());
            matrix.setYieldRate(BigDecimal.ZERO);
            matrix.setSetupTime(new BigDecimal("0.12345"));
            assertFalse(validator.validate(matrix).isEmpty());
            matrix.setSetupTime(BigDecimal.ZERO);
            matrix.setChangeoverCost(new BigDecimal("-1"));
            assertFalse(validator.validate(matrix).isEmpty());
            matrix.setChangeoverCost(BigDecimal.ZERO);
            assertTrue(validator.validate(matrix).isEmpty());

            PoolCapacityBucketDTO bucket = new PoolCapacityBucketDTO();
            bucket.setPoolCode("POOL");
            bucket.setBucketStartDate(LocalDate.of(2026, 10, 29));
            bucket.setBucketGranularity("DAY");
            bucket.setAvailableHours(BigDecimal.ZERO);
            assertTrue(validator.validate(bucket).isEmpty());
            bucket.setBucketGranularity("WEEK");
            assertTrue(validator.validate(bucket).isEmpty());
            bucket.setBucketGranularity("MONTH");
            assertFalse(validator.validate(bucket).isEmpty());
            bucket.setBucketGranularity("DAY");
            bucket.setAvailableHours(new BigDecimal("-1"));
            assertFalse(validator.validate(bucket).isEmpty());
            bucket.setAvailableHours(new BigDecimal("12.12345"));
            assertFalse(validator.validate(bucket).isEmpty());
            bucket.setAvailableHours(BigDecimal.ONE);
            bucket.setBucketStartDate(null);
            assertFalse(validator.validate(bucket).isEmpty());
        }
    }

    /**
     * 验证矩阵关联快照、批内重复、更新主键回填及逐行零数据库访问。
     */
    @Test
    void validatesMatrixImportFromBatchCache() {
        ResourcePoolMapper pools = mock(ResourcePoolMapper.class);
        ItemMapper items = mock(ItemMapper.class);
        IPoolItemMatrixService persistence = mock(IPoolItemMatrixService.class);
        ResourcePool pool = new ResourcePool();
        pool.setId(1L);
        pool.setPoolCode("POOL");
        pool.setPoolName("资源池");
        Item item = new Item();
        item.setId(2L);
        item.setItemCode("ITEM");
        item.setItemName("物料");
        PoolItemMatrix existing = new PoolItemMatrix();
        existing.setId(3L);
        existing.setPoolCode("POOL");
        existing.setItemCode("ITEM");
        when(pools.selectList(any())).thenReturn(List.of(pool));
        when(items.selectList(any())).thenReturn(List.of(item));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(existing));
        PoolItemMatrixExcelService service = new PoolItemMatrixExcelService(persistence, Mappers.getMapper(PoolItemMatrixConvert.class));
        ReflectionTestUtils.setField(service, "resourcePoolMapper", pools);
        ReflectionTestUtils.setField(service, "itemMapper", items);
        PoolItemMatrix row = new PoolItemMatrix();
        row.setPoolCode("pool");
        row.setItemCode("item");
        List<PoolItemMatrix> rows = List.of(row);

        var validationData = new ImportValidationContext<>(0, true, "admin", rows);
        service.prepareValidation(validationData);
        var context = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        List<String> errors = new ArrayList<>();
        service.validateForeignKey(row, context, errors);
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(1L, row.getPoolId());
        assertEquals("资源池", row.getPoolName());
        assertEquals(2L, row.getItemId());
        assertEquals("物料", row.getItemName());
        assertEquals(3L, row.getId());
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        assertFalse(errors.isEmpty());
        errors.clear();
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, new ImportValidationContext<>(2, false, "admin", rows, validationData), errors);
        assertTrue(errors.contains("消耗矩阵组合已存在"));
        errors.clear();
        row.setItemCode("MISSING");
        service.validateForeignKey(row, context, errors);
        assertTrue(errors.contains("物料编码不存在"));
        verify(pools).selectList(any());
        verify(items).selectList(any());
        verify(persistence).list(any(Wrapper.class));
        verifyNoMoreInteractions(pools, items, persistence);
    }

    /**
     * 验证产能桶三字段组合唯一性、更新和缓存关联校验。
     */
    @Test
    void validatesBucketImportFromBatchCache() {
        ResourcePoolMapper pools = mock(ResourcePoolMapper.class);
        IPoolCapacityBucketService persistence = mock(IPoolCapacityBucketService.class);
        ResourcePool pool = new ResourcePool();
        pool.setId(1L);
        pool.setPoolCode("POOL");
        pool.setPoolName("资源池");
        PoolCapacityBucket existing = new PoolCapacityBucket();
        existing.setId(3L);
        existing.setPoolCode("POOL");
        existing.setBucketStartDate(LocalDate.of(2026, 10, 29));
        existing.setBucketGranularity("DAY");
        when(pools.selectList(any())).thenReturn(List.of(pool));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(existing));
        PoolCapacityBucketExcelService service = new PoolCapacityBucketExcelService(persistence, Mappers.getMapper(PoolCapacityBucketConvert.class));
        ReflectionTestUtils.setField(service, "resourcePoolMapper", pools);
        PoolCapacityBucket row = new PoolCapacityBucket();
        row.setPoolCode("POOL");
        row.setBucketStartDate(existing.getBucketStartDate());
        row.setBucketGranularity("DAY");
        List<PoolCapacityBucket> rows = List.of(row);

        var validationData = new ImportValidationContext<>(0, true, "admin", rows);
        service.prepareValidation(validationData);
        var context = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        List<String> errors = new ArrayList<>();
        service.validateForeignKey(row, context, errors);
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(1L, row.getPoolId());
        assertEquals(3L, row.getId());
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        assertFalse(errors.isEmpty());
        errors.clear();
        row.setBucketGranularity("WEEK");
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        assertTrue(errors.isEmpty());
        verify(pools).selectList(any());
        verify(persistence).list(any(Wrapper.class));
        verifyNoMoreInteractions(pools, persistence);
    }
}
