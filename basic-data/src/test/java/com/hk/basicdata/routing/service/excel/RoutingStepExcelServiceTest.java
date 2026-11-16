package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.routing.convert.RoutingStepConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.excel.RoutingStepExcel;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.service.IRoutingStepService;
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
 * 验证工艺路径步骤导入的组合唯一性、覆盖更新与关联解析。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
class RoutingStepExcelServiceTest {

    /**
     * 字段校验资源工厂。
     */
    private ValidatorFactory factory;

    /**
     * 业务持久化替身。
     */
    private IRoutingStepService persistence;

    /**
     * 工序查询替身。
     */
    private RoutingMapper routings;

    /**
     * 真实导入策略。
     */
    private RoutingStepExcelService excel;

    /**
     * 创建带真实转换器与校验器的导入流程。
     */
    @BeforeEach
    void prepare() {
        factory = Validation.buildDefaultValidatorFactory();
        persistence = mock(IRoutingStepService.class);
        routings = mock(RoutingMapper.class);
        excel = new RoutingStepExcelService(persistence, Mappers.getMapper(RoutingStepConvert.class));
        ReflectionTestUtils.setField(excel, "routingMapper", routings);
        ReflectionTestUtils.setField(excel, "validator", factory.getValidator());
        ReflectionTestUtils.setField(excel, "importLogService", mock(ImportLogService.class));
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of());
        when(persistence.saveBatch(anyCollection())).thenReturn(true);
        when(persistence.updateBatchById(anyCollection())).thenReturn(true);
        var operation = new Routing();
        operation.setId(11L);
        operation.setRoutingCode("R01");
        operation.setRoutingName("切割");
        when(routings.selectList(any(Wrapper.class))).thenReturn(List.of(operation));
    }

    /**
     * 释放校验资源。
     */
    @AfterEach
    void close() {
        factory.close();
    }

    /**
     * 同路径不同位置可复用工序，相同位置忽略编码大小写及尾空格判重。
     */
    @Test
    void detectsPositionDuplicatesAndAllowsReentry() {
        var result = excel.importData(List.of(row("P01", 1), row("P01", 2), row("p01 ", 1)), false, "tester");
        assertEquals(2, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("首次出现于第2行"));
        verify(persistence).saveBatch(argThat(rows -> rows.size() == 2 && rows.stream().allMatch(
                item -> Long.valueOf(11L).equals(item.getRoutingId()) && "切割".equals(item.getRoutingName()))));
    }

    /**
     * 覆盖更新按路径编号及顺序号定位记录，而非按工序定位。
     */
    @Test
    void updatesOnlyTheMatchedPathPosition() {
        var stored = new RoutingStep();
        stored.setId(77L);
        stored.setRoutingStepCode("P01");
        stored.setSeqNo(1);
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(stored));
        assertEquals(1, excel.importData(List.of(row("p01", 1)), false, "tester").getErrorCount());
        var result = excel.importData(List.of(row("p01", 1), row("P01", 2)), true, "tester");
        assertEquals(2, result.getSuccessCount());
        verify(persistence).updateBatchById(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(
                item -> Long.valueOf(77L).equals(item.getId()) && item.getSeqNo() == 1)));
        verify(persistence).saveBatch(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(
                item -> item.getId() == null && item.getSeqNo() == 2)));
    }

    /**
     * 无效工序、路径编号及顺序号均在保存前拒绝。
     */
    @Test
    void rejectsInvalidFieldsAndMissingOperation() {
        var missing = row("P01", 1);
        missing.setRoutingCode("MISSING");
        var result = excel.importData(List.of(missing, row("", 2), row("P02", 0), row("P03", 10000), row("P".repeat(21), 1)), false, "tester");
        assertEquals(5, result.getErrorCount());
        assertEquals(0, result.getSuccessCount());
        verify(persistence, never()).saveBatch(anyCollection());
    }

    /**
     * 创建必填导入行，工序名称从数据库重新解析。
     *
     * @param code 路径编号
     * @param sequence 顺序号
     * @return 导入行
     */
    private RoutingStepExcel row(String code, int sequence) {
        var row = new RoutingStepExcel();
        row.setRoutingStepCode(code);
        row.setSeqNo(sequence);
        row.setRoutingCode("R01");
        return row;
    }
}
