package com.hk.basicdata.service.excel;

import com.hk.basicdata.domain.dto.ItemSubstituteDTO;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 替代料输入约束测试。
 *
 * @author hk
 * @date 2026-10-27 14:30:00
 */
class ItemSubstituteValidationTest {

    /**
     * 验证数字精度、日期区间和双物料编码约束。
     */
    @Test
    void validatesNumericDatesAndRelation() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            ItemSubstituteDTO dto = new ItemSubstituteDTO();
            dto.setPrimaryItemCode("A");
            dto.setSubstituteItemCode("B");
            dto.setAltPriority(0);
            dto.setDrawQty(new BigDecimal("99999.9999"));
            dto.setEnabledFlag("是");
            dto.setSubExtraCost(new BigDecimal("-1.2345"));
            assertTrue(validator.validate(dto).isEmpty());
            dto.setDrawQty(BigDecimal.ZERO);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setDrawQty(new BigDecimal("1.00001"));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setDrawQty(BigDecimal.ONE);
            dto.setAltPriority(100);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setAltPriority(99);
            dto.setEffectiveFrom(LocalDate.of(2026, 10, 27));
            dto.setEffectiveTo(LocalDate.of(2026, 10, 26));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEffectiveTo(dto.getEffectiveFrom());
            assertTrue(validator.validate(dto).isEmpty());
            dto.setSubstituteItemCode("a");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setSubstituteItemCode("B");
            dto.setPrimaryItemCode("A".repeat(21));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setPrimaryItemCode("A");
            dto.setEnabledFlag("YES");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setEnabledFlag("否");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setEnabledFlag(null);
            assertFalse(validator.validate(dto).isEmpty());
        }
    }
}
