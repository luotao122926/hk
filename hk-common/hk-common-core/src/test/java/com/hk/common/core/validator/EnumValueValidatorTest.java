package com.hk.common.core.validator;

import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.DataType;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证枚举约束在标准参数校验流程中的编码和空值边界。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
class EnumValueValidatorTest {

    /**
     * 验证枚举合法编码可用，未知编码、错误大小写与空白不会通过校验。
     */
    @Test
    void shouldValidateCodesUsingTheDeclaredEnum() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            for (DataType type : DataType.values()) {
                assertTrue(validator.validate(new TypeRequest(type.name())).isEmpty());
            }
            assertFalse(validator.validate(new TypeRequest("INVALID")).isEmpty());
            assertFalse(validator.validate(new TypeRequest("string")).isEmpty());
            assertFalse(validator.validate(new TypeRequest("")).isEmpty());
            assertTrue(validator.validate(new TypeRequest(null)).isEmpty());
        }
    }

    /**
     * 承接待校验字段，模拟请求对象上的枚举约束。
     *
     * @param dataType 字段类型
     * @author hk
     * @date 2026-10-15 16:00:00
     */
    private record TypeRequest(@EnumValue(DataType.class) String dataType) {
    }
}
