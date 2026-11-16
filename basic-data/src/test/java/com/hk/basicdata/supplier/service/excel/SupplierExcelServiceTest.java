package com.hk.basicdata.supplier.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.supplier.convert.SupplierConvert;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.excel.SupplierExcel;
import com.hk.basicdata.supplier.service.ISupplierService;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.importer.service.ImportLogService;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证供应商导入的批内重复、覆盖更新、关联快照和公共字段约束。
 *
 * @author hk
 * @date 2026-11-13 17:30:00
 */
class SupplierExcelServiceTest {

    /**
     * 校验资源工厂。
     */
    private ValidatorFactory factory;

    /**
     * 供应商持久化替身。
     */
    private ISupplierService persistence;

    /**
     * 组织查询替身。
     */
    private OrganizationMapper organizations;

    /**
     * 真实导入导出策略。
     */
    private SupplierExcelService excel;

    /**
     * 构造包含真实转换器、批次校验和日志隔离的导入流程。
     */
    @BeforeEach
    void prepare() {
        factory = Validation.buildDefaultValidatorFactory();
        persistence = mock(ISupplierService.class);
        organizations = mock(OrganizationMapper.class);
        excel = new SupplierExcelService(persistence, Mappers.getMapper(SupplierConvert.class));
        ReflectionTestUtils.setField(excel, "organizationMapper", organizations);
        ReflectionTestUtils.setField(excel, "validator", factory.getValidator());
        ReflectionTestUtils.setField(excel, "importLogService", mock(ImportLogService.class));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of());
        when(organizations.selectList(any())).thenReturn(List.of());
        when(persistence.saveBatch(anyCollection())).thenReturn(true);
        when(persistence.updateBatchById(anyCollection())).thenReturn(true);
    }

    /**
     * 释放校验资源。
     */
    @AfterEach
    void close() {
        factory.close();
    }

    /**
     * 同批编码忽略尾空格及大小写进行重复检测，各导入批次独立。
     */
    @Test
    void detectsBatchDuplicatesWithoutLeakingAcrossImports() {
        var result = excel.importData(List.of(row("S01"), row("s01 ")), false, "tester");
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("首次出现于第2行"));
        assertEquals(1, excel.importData(List.of(row("S01")), false, "tester").getSuccessCount());
    }

    /**
     * 已有编码与组织组合默认拒绝，启用覆盖后按匹配主键更新并从组织表重新生成快照。
     */
    @Test
    void updatesExistingByCodeAndResolvesOrganizationSnapshot() {
        var original = new Supplier();
        original.setId(77L);
        original.setSupplierCode("S01");
        original.setOrgCode("ORG01");
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(original));
        var organization = new Organization();
        organization.setId(11L);
        organization.setOrgCode("ORG01");
        organization.setOrgName("真实组织");
        when(organizations.selectList(any())).thenReturn(List.of(organization));
        var item = row("S01");
        item.setOrgCode("ORG01");
        item.setOrgName("伪造名称");
        assertEquals(1, excel.importData(List.of(item), false, "tester").getErrorCount());
        assertEquals(1, excel.importData(List.of(item), true, "tester").getSuccessCount());
        verify(persistence).updateBatchById(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(
                value -> value.getId().equals(77L) && value.getOrgId().equals(11L)
                        && "真实组织".equals(value.getOrgName()) && "0".equals(value.getStatus()))));
        verify(persistence, never()).saveBatch(anyCollection());
    }

    /**
     * 跨组织同编码允许同批导入，组合相同才重复，覆盖更新匹配对应组织而不串行。
     */
    @Test
    void importsAndUpdatesSuppliersWithinTheirOwnOrganizations() {
        var firstOrg = new Organization();
        firstOrg.setId(11L);
        firstOrg.setOrgCode("ORG01");
        firstOrg.setOrgName("组织一");
        var secondOrg = new Organization();
        secondOrg.setId(12L);
        secondOrg.setOrgCode("ORG02");
        secondOrg.setOrgName("组织二");
        when(organizations.selectList(any())).thenReturn(List.of(firstOrg, secondOrg));
        var first = row("S01");
        first.setOrgCode("ORG01");
        var second = row("S01");
        second.setOrgCode("ORG02");
        var result = excel.importData(List.of(first, second, row("S01")), false, "tester");
        assertEquals(3, result.getSuccessCount());
        assertEquals(0, result.getErrorCount());
        var duplicate = row("s01 ");
        duplicate.setOrgCode("org02 ");
        result = excel.importData(List.of(second, duplicate), false, "tester");
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
        var storedFirst = new Supplier();
        storedFirst.setId(77L);
        storedFirst.setSupplierCode("S01");
        storedFirst.setOrgCode("ORG01");
        var storedSecond = new Supplier();
        storedSecond.setId(88L);
        storedSecond.setSupplierCode("S01");
        storedSecond.setOrgCode("ORG02");
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(storedSecond, storedFirst));
        result = excel.importData(List.of(second, first, row("S01")), true, "tester");
        assertEquals(3, result.getSuccessCount());
        verify(persistence).updateBatchById(argThat(rows -> rows.size() == 2 && rows.stream().allMatch(item ->
                "ORG01".equals(item.getOrgCode()) && Long.valueOf(77L).equals(item.getId())
                        || "ORG02".equals(item.getOrgCode()) && Long.valueOf(88L).equals(item.getId()))));
        verify(persistence).saveBatch(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(item ->
                item.getOrgCode() == null && item.getId() == null)));
    }

    /**
     * 非法类别、非法状态和不存在的组织均由真实导入流程拒绝且不保存。
     */
    @Test
    void rejectsInvalidEnumsAndMissingOrganization() {
        var badType = row("S01");
        badType.setSupplierType("INVALID");
        var badStatus = row("S02");
        badStatus.setStatus("INVALID");
        var badOrg = row("S03");
        badOrg.setOrgCode("MISSING");
        var result = excel.importData(List.of(badType, badStatus, badOrg), false, "tester");
        assertEquals(3, result.getErrorCount());
        assertEquals(0, result.getSuccessCount());
        assertTrue(result.getErrorLog().contains("供应商类别"));
        assertTrue(result.getErrorLog().contains("数据状态"));
        assertTrue(result.getErrorLog().contains("组织编码不存在"));
        verify(persistence, never()).saveBatch(anyCollection());
    }

    /**
     * 类别支持中文和编码导入、中文导出，空值保持可空语义。
     *
     * @throws Exception 字段元数据不存在时抛出
     */
    @Test
    void convertsEnumLabelsAndCodes() throws Exception {
        var field = SupplierExcel.class.getDeclaredField("supplierType");
        var annotation = field.getAnnotation(Excel.class);
        var converter = new EnumExcelConverter();
        assertEquals("OUTSOURCING", converter.importValue("外协", field, annotation));
        assertEquals("TRADING", converter.importValue("TRADING", field, annotation));
        assertEquals("原材料", converter.exportValue("RAW_MATERIAL", field, annotation));
        assertNull(converter.importValue("", field, annotation));
        assertThrows(RuntimeException.class, () -> converter.importValue("未知", field, annotation));
    }

    /**
     * 创建仅包含必填字段的导入行。
     *
     * @param code 供应商编码
     * @return 导入模型
     */
    private SupplierExcel row(String code) {
        var row = new SupplierExcel();
        row.setSupplierCode(code);
        row.setSupplierName("测试供应商");
        return row;
    }
}
