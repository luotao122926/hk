package com.hk.system.enums;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.domain.User;
import com.hk.system.domain.dto.DataScopeDTO;
import com.hk.system.domain.dto.MenuDTO;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通用启停状态与业务运行状态的校验边界测试。
 *
 * @author hk
 * @date 2026-10-28 18:00:00
 */
class CommonStatusValidationTest {

    /**
     * DTO 继承属性和数据库实体使用相同的校验，未传状态仍由业务处理默认值。
     */
    @Test
    void validatesInheritedStatusWithoutRestrictingBaseDto() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            for (BaseDTO dto : List.of(new UserDTO(), new MenuDTO(), new DataScopeDTO())) {
                for (String value : List.of("0", "1")) {
                    dto.setStatus(value);
                    assertTrue(validator.validateProperty(dto, "status").isEmpty());
                }
                for (String value : List.of("", "2", "启用", "ENABLED", " 0")) {
                    dto.setStatus(value);
                    assertFalse(validator.validateProperty(dto, "status").isEmpty());
                }
                dto.setStatus(null);
                assertTrue(validator.validateProperty(dto, "status").isEmpty());
            }
            User user = new User();
            user.setStatus("2");
            assertFalse(validator.validateProperty(user, "status").isEmpty());
            BaseDTO businessStatus = new BaseDTO();
            businessStatus.setStatus("RUNNING");
            assertTrue(validator.validateProperty(businessStatus, "status").isEmpty());
        }
    }
}
