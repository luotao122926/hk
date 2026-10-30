package com.hk.basicdata.service.excel;

import com.hk.basicdata.convert.PoolConsumableConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.PoolConsumable;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.domain.excel.PoolConsumableExcel;
import com.hk.basicdata.enums.ConsumptionBaseType;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.IPoolConsumableService;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.REFERENCES;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 资源池耗材字段约束、枚举转换及导入批次隔离测试。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
class PoolConsumableValidationTest {

    /**
     * 验证系数精度、日期范围、必填关联与枚举限制，可选产出物料允许为空。
     */
    @Test
    void validatesBoundariesAndOptionalOutput() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            PoolConsumableDTO dto = new PoolConsumableDTO();
            dto.setPoolCode("POOL");
            dto.setConsumableItemCode("SPARE");
            dto.setConsumptionBaseType(ConsumptionBaseType.RUN_HOURS.getCode());
            dto.setConsumptionRate(new BigDecimal("99999999.9999"));
            dto.setStatus("0");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setConsumptionRate(BigDecimal.ZERO);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setConsumptionRate(new BigDecimal("0.00001"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setConsumptionRate(new BigDecimal("100000000"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setConsumptionRate(new BigDecimal("0.0001"));
            dto.setEffectiveFrom(LocalDate.of(2026, 10, 30));
            dto.setEffectiveTo(LocalDate.of(2026, 10, 29));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEffectiveTo(dto.getEffectiveFrom());
            assertTrue(validator.validate(dto).isEmpty());
            dto.setConsumptionBaseType("UNKNOWN");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setConsumptionBaseType(ConsumptionBaseType.OUTPUT.getCode());
            dto.setStatus("UNKNOWN");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setStatus("0");
            dto.setConsumableItemCode(" ");
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 验证两个物料角色共用一次查询、关联快照覆盖外部值且逐行校验不访问数据库。
     */
    @Test
    void preloadsRelationsOnceAndKeepsBatchesIsolated() {
        var persistence = mock(IPoolConsumableService.class);
        var itemMapper = mock(ItemMapper.class);
        var poolMapper = mock(ResourcePoolMapper.class);
        var converter = Mappers.getMapper(PoolConsumableConvert.class);
        var excel = new PoolConsumableExcelService(persistence, converter);
        ReflectionTestUtils.setField(excel, "itemMapper", itemMapper);
        ReflectionTestUtils.setField(excel, "resourcePoolMapper", poolMapper);
        Item output = new Item();
        output.setId(2L);
        output.setItemCode("OUTPUT");
        output.setItemName("数据库产出物料");
        Item spare = new Item();
        spare.setId(3L);
        spare.setItemCode("SPARE");
        spare.setItemName("数据库耗材");
        ResourcePool pool = new ResourcePool();
        pool.setId(1L);
        pool.setPoolCode("POOL");
        pool.setPoolName("数据库资源池");
        when(itemMapper.selectList(any())).thenReturn(List.of(output, spare));
        when(poolMapper.selectList(any())).thenReturn(List.of(pool));
        PoolConsumable first = new PoolConsumable();
        first.setPoolCode("pool");
        first.setOutputItemCode("output");
        first.setConsumableItemCode("spare");
        first.setOutputItemName("伪造名称");
        PoolConsumable second = new PoolConsumable();
        second.setPoolCode("POOL");
        second.setConsumableItemCode("SPARE");
        second.setOutputItemId(99L);
        second.setOutputItemName("应清理的旧名称");
        var data = List.of(first, second);
        var context = new ImportValidationContext<>(0, false, "test", data);
        excel.prepareValidation(context);
        var errors = new ArrayList<String>();
        excel.validateForeignKey(first, context, errors);
        excel.validateForeignKey(second, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(1L, first.getPoolId());
        assertEquals("POOL", first.getPoolCode());
        assertEquals("数据库资源池", first.getPoolName());
        assertEquals(2L, first.getOutputItemId());
        assertEquals("OUTPUT", first.getOutputItemCode());
        assertEquals("数据库产出物料", first.getOutputItemName());
        assertEquals(3L, first.getConsumableItemId());
        assertEquals("数据库耗材", first.getConsumableItemName());
        assertNull(second.getOutputItemId());
        assertNull(second.getOutputItemCode());
        assertNull(second.getOutputItemName());
        second.setOutputItemCode("MISSING");
        excel.validateForeignKey(second, context, errors);
        assertEquals(List.of("产出物料编码不存在"), errors);
        var isolated = new ImportValidationContext<PoolConsumable>(0, false, "test", List.of());
        assertTrue(isolated.getCache(REFERENCES, Item.class).isEmpty());
        verify(itemMapper, times(1)).selectList(any());
        verify(poolMapper, times(1)).selectList(any());
        verifyNoMoreInteractions(itemMapper, poolMapper, persistence);
        assertThrows(ServiceException.class, () -> excel.prepareValidation(
                new ImportValidationContext<>(0, true, "test", data)));
    }

    /**
     * 验证三个消耗基数编码与中文名称均可导入，导出使用中文名称。
     *
     * @throws Exception 注解读取失败时抛出
     */
    @Test
    void convertsConsumptionEnums() throws Exception {
        var field = PoolConsumableExcel.class.getDeclaredField("consumptionBaseType");
        Excel annotation = field.getAnnotation(Excel.class);
        var converter = new EnumExcelConverter();
        for (ConsumptionBaseType type : ConsumptionBaseType.values()) {
            assertEquals(type.getValue(), converter.exportValue(type.getCode(), field, annotation));
            assertEquals(type.getCode(), converter.importValue(type.getValue(), field, annotation));
            assertEquals(type.getCode(), converter.importValue(type.getCode(), field, annotation));
        }
    }
}
