package com.hk.basicdata.calendar;

import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.excel.ResourceCalendarInstanceExcel;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.common.core.excel.annotation.Excel;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证资源日历对象枚举、数值约束与导入导出枚举声明。
 *
 * @author hk
 * @date 2026-11-11
 */
class ResourceCalendarInstanceValidationTest {
    /**
     * 类型只接受资源池和资源编码，禁止负数及无效查询范围。
     */
    @Test
    void validatesObjectTypeAndHours() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var dto = new ResourceCalendarInstanceDTO();
            dto.setObjectId(1L);
            dto.setObjectCode("R01");
            dto.setObjectType("RESOURCE_POOL");
            dto.setCalDate(LocalDate.of(2026,11,11));
            dto.setEffectiveAvailableHours(new BigDecimal("0.033333"));
            assertTrue(validator.validate(dto).isEmpty());
            dto.setObjectType("RESOURCE");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setObjectType("ORGANIZATION");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setObjectType("RESOURCE");
            dto.setEffectiveAvailableHours(BigDecimal.valueOf(-1));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEffectiveAvailableHours(BigDecimal.ZERO);
            dto.setCalDateStart(dto.getCalDate());
            dto.setCalDateEnd(dto.getCalDate().minusDays(1));
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 导入导出模型明确绑定公共枚举转换器所读取的枚举类型。
     *
     * @throws Exception 字段元数据不存在时抛出
     */
    @Test
    void declaresExcelEnumContract() throws Exception {
        var excel = ResourceCalendarInstanceExcel.class.getDeclaredField("objectType").getAnnotation(Excel.class);
        assertEquals(CalendarObjectType.class, excel.enumClass());
        assertEquals("资源池", CalendarObjectType.RESOURCE_POOL.getValue());
        assertEquals("RESOURCE", CalendarObjectType.RESOURCE.getCode());
    }
}
