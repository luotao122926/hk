package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.convert.PlanLocationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.excel.PlanLocationExcel;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.service.IPlanLocationService;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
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
 * 计划地点导入校验及枚举转换测试。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
class PlanLocationValidationTest {

    /**
     * 校验可选组织、批次重复及更新主键，逐行校验不查询数据库。
     */
    @Test
    void validatesOptionalOrganizationAndUniquenessWithoutRowQueries() {
        OrganizationMapper organizations = mock(OrganizationMapper.class);
        IPlanLocationService persistence = mock(IPlanLocationService.class);
        Organization organization = new Organization();
        organization.setId(8L);
        organization.setOrgCode("ORG");
        organization.setOrgName("生产组织");
        PlanLocation existing = location("PL");
        existing.setId(3L);
        when(organizations.selectList(any())).thenReturn(List.of(organization));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(existing));
        PlanLocationExcelService service = new PlanLocationExcelService(persistence, Mappers.getMapper(PlanLocationConvert.class));
        ReflectionTestUtils.setField(service, "organizationMapper", organizations);
        PlanLocation row = location("pl");
        row.setOrgCode("org");
        List<PlanLocation> rows = List.of(row);

        var validationData = new ImportValidationContext<>(0, true, "admin", rows);
        service.prepareValidation(validationData);
        var context = new ImportValidationContext<>(2, true, "admin", rows, validationData);
        List<String> errors = new ArrayList<>();
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", row, context, errors);
        service.validateForeignKey(row, context, errors);
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, context, errors);
        assertTrue(errors.isEmpty());
        assertEquals(3L, row.getId());
        assertEquals(8L, row.getOrgId());
        assertEquals("ORG", row.getOrgCode());
        assertEquals("生产组织", row.getOrgName());
        ReflectionTestUtils.invokeMethod(service, "validateBatchUnique", location("PL"), context, errors);
        assertTrue(errors.stream().anyMatch(error -> error.contains("重复")));
        errors.clear();
        row.setOrgCode("");
        service.validateForeignKey(row, context, errors);
        assertTrue(errors.isEmpty());
        assertNull(row.getOrgId());
        assertNull(row.getOrgCode());
        assertNull(row.getOrgName());
        row.setOrgCode("MISSING");
        service.validateForeignKey(row, context, errors);
        assertTrue(errors.contains("所属组织编码不存在"));
        errors.clear();
        ReflectionTestUtils.invokeMethod(service, "validateUniqueness", row, new ImportValidationContext<>(2, false, "admin", rows, validationData), errors);
        assertTrue(errors.contains("计划地点代码已存在"));
        verify(organizations, times(1)).selectList(any());
        verify(persistence, times(1)).list(any(Wrapper.class));
        verifyNoMoreInteractions(organizations, persistence);
    }

    /**
     * 校验必填、长度、地点类型、公共是否枚举及默认值。
     */
    @Test
    void validatesFieldsAndDefaultEnabledValues() {
        PlanLocationExcelService service = new PlanLocationExcelService(mock(IPlanLocationService.class), Mappers.getMapper(PlanLocationConvert.class));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            PlanLocation row = location("");
            row.setLocationName("X".repeat(51));
            row.setLocationType("未知类型");
            row.setStatus("Y");
            ImportValidationContext<PlanLocation> context =
                    new ImportValidationContext<>(2, false, "admin", List.of(row));
            List<String> errors = new ArrayList<>();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertTrue(errors.contains("计划地点代码不能为空"));
            assertTrue(errors.contains("地点名称不能超过50个字符"));
            assertTrue(errors.contains("地点类型只能为工厂、仓或DC"));
            assertTrue(errors.contains("状态只能为0（启用）或1（停用）"));
            row = location("X".repeat(21));
            errors.clear();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertTrue(errors.contains("计划地点代码不能超过20个字符"));
            row = location("PL");
            errors.clear();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", row, context, errors);
            assertTrue(errors.isEmpty());
            assertEquals("0", row.getStatus());
        }
    }

    /**
     * 验证 Excel 枚举转换与数据库存储值一致。
     *
     * @throws Exception 字段反射失败时抛出
     */
    @Test
    void convertsEnumsUsingActualStoredValues() throws Exception {
        EnumExcelConverter converter = new EnumExcelConverter();
        var enabled = PlanLocationExcel.class.getDeclaredField("status");
        Excel enabledExcel = enabled.getAnnotation(Excel.class);
        assertEquals("0", converter.importValue("启用", enabled, enabledExcel));
        assertEquals("1", converter.importValue("停用", enabled, enabledExcel));
        var type = PlanLocationExcel.class.getDeclaredField("locationType");
        Excel typeExcel = type.getAnnotation(Excel.class);
        assertEquals("工厂", converter.importValue("FACTORY", type, typeExcel));
        assertEquals("仓", converter.exportValue("仓", type, typeExcel));
    }

    /**
     * 构造最小有效地点，不预填组织和默认启用值。
     *
     * @param code 地点代码
     * @return 地点数据
     */
    private PlanLocation location(String code) {
        PlanLocation row = new PlanLocation();
        row.setPlanLocationCode(code);
        row.setLocationName("计划地点");
        return row;
    }
}
