package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.routing.convert.RoutingConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.excel.RoutingExcel;
import com.hk.basicdata.routing.service.IRoutingService;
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
 * 验证工序导入的编码重复、按编码覆盖及字段约束。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
class RoutingExcelServiceTest {

    /**
     * 校验资源工厂。
     */
    private ValidatorFactory factory;

    /**
     * 工序持久化替身。
     */
    private IRoutingService persistence;

    /**
     * 真实工序导入策略。
     */
    private RoutingExcelService excel;

    /**
     * 构造真实转换及校验流程，隔离数据库与日志写入。
     */
    @BeforeEach
    void prepare() {
        factory = Validation.buildDefaultValidatorFactory();
        persistence = mock(IRoutingService.class);
        excel = new RoutingExcelService(persistence, Mappers.getMapper(RoutingConvert.class));
        ReflectionTestUtils.setField(excel, "validator", factory.getValidator());
        ReflectionTestUtils.setField(excel, "importLogService", mock(ImportLogService.class));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of());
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
     * 大小写及尾空格不绕过批内重复检测，后续批次不残留重复状态。
     */
    @Test
    void rejectsBatchDuplicatesAndResetsBetweenImports() {
        var result = excel.importData(List.of(row("R01"), row("r01 ")), false, "tester");
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("首次出现于第2行"));
        assertEquals(1, excel.importData(List.of(row("R01")), false, "tester").getSuccessCount());
    }

    /**
     * 默认拒绝已有编码，支持更新时回填已有主键并使用默认状态。
     */
    @Test
    void updatesExistingCodeOnlyWhenEnabled() {
        var stored = new Routing();
        stored.setId(77L);
        stored.setRoutingCode("R01");
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(stored));
        assertEquals(1, excel.importData(List.of(row("r01")), false, "tester").getErrorCount());
        assertEquals(1, excel.importData(List.of(row("r01")), true, "tester").getSuccessCount());
        verify(persistence).updateBatchById(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(
                value -> Long.valueOf(77L).equals(value.getId()) && "0".equals(value.getStatus()))));
        verify(persistence, never()).saveBatch(anyCollection());
    }

    /**
     * 必填、长度和状态约束在导入保存前统一生效。
     */
    @Test
    void rejectsInvalidFieldsBeforeSaving() {
        var missingName = row("R01");
        missingName.setRoutingName(" ");
        var longCode = row("R".repeat(21));
        var longName = row("R03");
        longName.setRoutingName("名".repeat(51));
        var invalidStatus = row("R04");
        invalidStatus.setStatus("INVALID");
        var result = excel.importData(List.of(missingName, longCode, longName, invalidStatus), false, "tester");
        assertEquals(4, result.getErrorCount());
        assertEquals(0, result.getSuccessCount());
        verify(persistence, never()).saveBatch(anyCollection());
        verify(persistence, never()).updateBatchById(anyCollection());
    }

    /**
     * 创建仅填写必填业务字段的导入行。
     *
     * @param code 工序编码
     * @return 工序导入行
     */
    private RoutingExcel row(String code) {
        var row = new RoutingExcel();
        row.setRoutingCode(code);
        row.setRoutingName("测试工序");
        return row;
    }
}
