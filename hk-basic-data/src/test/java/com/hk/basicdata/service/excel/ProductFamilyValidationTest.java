package com.hk.basicdata.service.excel;

import com.hk.basicdata.convert.ProductFamilyConvert;
import com.hk.basicdata.domain.ProductFamily;
import com.hk.basicdata.domain.dto.ProductFamilyDTO;
import com.hk.basicdata.service.IProductFamilyService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * 产品组页面和导入字段约束测试。
 *
 * @author hk
 * @date 2026-10-27 14:00:00
 */
class ProductFamilyValidationTest {

    /**
     * 校验编码、名称和层级边界以及启用标识。
     */
    @Test
    void validatesRequestBoundaries() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            ProductFamilyDTO dto = new ProductFamilyDTO();
            dto.setProductFamilyCode("F".repeat(20));
            dto.setProductFamilyName("组".repeat(50));
            dto.setAggLevel(99);
            dto.setStatus("0");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setAggLevel(1);
            dto.setStatus("1");
            assertTrue(validator.validate(dto).isEmpty());
            dto.setProductFamilyCode("F".repeat(21));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setProductFamilyCode("F");
            dto.setProductFamilyName("组".repeat(51));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setProductFamilyName("产品组");
            dto.setAggLevel(0);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setAggLevel(100);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setAggLevel(null);
            assertFalse(validator.validate(dto).isEmpty());
            dto.setAggLevel(1);
            dto.setStatus("INVALID");
            assertFalse(validator.validate(dto).isEmpty());
        }
    }

    /**
     * 导入复用请求对象校验，不允许绕过页面字段约束。
     */
    @Test
    void validatesImportedFieldsWithSameContract() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ProductFamilyExcelService service = new ProductFamilyExcelService(mock(IProductFamilyService.class), Mappers.getMapper(ProductFamilyConvert.class));
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            ProductFamily item = new ProductFamily();
            item.setProductFamilyCode("F01");
            item.setProductFamilyName("产品组");
            item.setAggLevel(1);
            item.setStatus("0");
            var errors = new ArrayList<String>();
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", item, null, errors);
            assertTrue(errors.isEmpty());
            item.setAggLevel(100);
            item.setStatus("YES");
            ReflectionTestUtils.invokeMethod(service, "validateFieldLegal", item, null, errors);
            assertTrue(errors.size() >= 2);
        }
    }
}
