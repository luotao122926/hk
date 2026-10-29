package com.hk.basicdata.service.excel;

import com.hk.basicdata.convert.OrganizationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.service.IOrganizationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * 生产组织字段与导入组织图校验测试。
 *
 * @author hk
 * @date 2026-10-27 17:00:00
 */
class OrganizationValidationTest {

    /**
     * 验证同批上级引用、循环、缺失外键、字段长度和更新识别，且只预加载一次数据库。
     */
    @Test
    void validatesImportGraphAndFields() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var persistence = mock(IOrganizationService.class);
            Organization root = row("ROOT", null);
            root.setId(7L);
            when(persistence.list()).thenReturn(List.of(root));
            Organization child = row("CHILD", "ROOT");
            var service = new OrganizationExcelService();
            ReflectionTestUtils.setField(service, "organizationService", persistence);
            ReflectionTestUtils.setField(service, "organizationConvert", Mappers.getMapper(OrganizationConvert.class));
            ReflectionTestUtils.setField(service, "fieldValidator", factory.getValidator());
            var validationData = new ValidationData<Organization, Long, Void, Void>();
            List<Organization> rows = List.of(root, child);
            service.prepareValidation(rows, true, "hk", validationData);
            var context = new ImportValidationContext<>(1, true, "hk", rows, validationData);
            var errors = new ArrayList<String>();
            service.validateFieldLegal(child, context, errors);
            assertTrue(errors.isEmpty());
            service.validateUniqueness(root, context, errors);
            assertEquals(7L, root.getId());
            child.setParentOrgCode("MISSING");
            service.validateFieldLegal(child, context, errors);
            assertTrue(errors.contains("上级组织编码不存在"));
            errors.clear();
            child.setParentOrgCode("ROOT");
            root.setParentOrgCode("CHILD");
            service.validateFieldLegal(child, context, errors);
            assertTrue(errors.contains("上级组织不能形成循环层级"));
            root.setParentOrgCode(null);
            errors.clear();
            child.setOrgLevel(100);
            child.setStatus("YES");
            child.setOrgName("长".repeat(51));
            service.validateFieldLegal(child, context, errors);
            assertTrue(errors.contains("组织层级不能超过99"));
            assertTrue(errors.contains("状态只能为0（启用）或1（停用）"));
            assertTrue(errors.contains("组织名称不能超过50个字符"));
            verify(persistence, times(1)).list();
            verifyNoMoreInteractions(persistence);
        }
    }

    /**
     * 创建有效组织记录。
     *
     * @param code   组织编码
     * @param parent 上级组织编码
     * @return 有效组织
     */
    private Organization row(String code, String parent) {
        Organization row = new Organization();
        row.setOrgCode(code);
        row.setOrgName("生产组织");
        row.setParentOrgCode(parent);
        row.setOrgLevel(1);
        row.setStatus("0");
        return row;
    }
}
