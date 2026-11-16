package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.routing.convert.RoutingResourcePoolConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.basicdata.routing.domain.RoutingResourcePool;
import com.hk.basicdata.routing.domain.excel.RoutingResourcePoolExcel;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.service.IRoutingResourcePoolService;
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
 * 验证工序资源池导入的组合唯一性、覆盖更新与关联解析。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
class RoutingResourcePoolExcelServiceTest {

    /**
     * 字段校验资源工厂。
     */
    private ValidatorFactory factory;

    /**
     * 业务持久化替身。
     */
    private IRoutingResourcePoolService persistence;

    /**
     * 工序查询替身。
     */
    private RoutingMapper routings;

    /**
     * 资源池查询替身。
     */
    private ResourcePoolMapper pools;

    /**
     * 真实导入策略。
     */
    private RoutingResourcePoolExcelService excel;

    /**
     * 创建带真实转换器与校验器的导入流程。
     */
    @BeforeEach
    void prepare() {
        factory = Validation.buildDefaultValidatorFactory();
        persistence = mock(IRoutingResourcePoolService.class);
        routings = mock(RoutingMapper.class);
        excel = new RoutingResourcePoolExcelService(persistence, Mappers.getMapper(RoutingResourcePoolConvert.class));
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
        var other = new Routing();
        other.setId(12L);
        other.setRoutingCode("R02");
        other.setRoutingName("装配");
        when(routings.selectList(any(Wrapper.class))).thenReturn(List.of(operation, other));
        pools = mock(ResourcePoolMapper.class);
        ReflectionTestUtils.setField(excel, "resourcePoolMapper", pools);
        var firstPool = new ResourcePool();
        firstPool.setId(21L);
        firstPool.setPoolCode("P01");
        firstPool.setPoolName("主用池");
        var secondPool = new ResourcePool();
        secondPool.setId(22L);
        secondPool.setPoolCode("P02");
        secondPool.setPoolName("备用池");
        when(pools.selectList(any(Wrapper.class))).thenReturn(List.of(firstPool, secondPool));
    }

    /**
     * 释放校验资源。
     */
    @AfterEach
    void close() {
        factory.close();
    }

    /**
     * 工序及资源池形成多对多关系，重复组合按规范化编码检测。
     */
    @Test
    void allowsManyToManyButRejectsDuplicatePair() {
        var result = excel.importData(List.of(row("R01", "P01"), row("R01", "P02"), row("R02", "P01"), row("r01", "p01")), false, "tester");
        assertEquals(3, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
        assertTrue(result.getErrorLog().contains("首次出现于第2行"));
        verify(persistence).saveBatch(argThat(rows -> rows.size() == 3 && rows.stream().allMatch(
                item -> item.getRoutingId() != null && item.getPoolId() != null && item.getPoolName() != null)));
    }

    /**
     * 覆盖更新按工序和资源池组合定位，新增其他组合不串行。
     */
    @Test
    void updatesOnlyTheMatchedAssociation() {
        var stored = new RoutingResourcePool();
        stored.setId(77L);
        stored.setRoutingId(11L);
        stored.setPoolCode("P01");
        when(persistence.list(any(Wrapper.class))).thenReturn(List.of(stored));
        assertEquals(1, excel.importData(List.of(row("R01", "P01")), false, "tester").getErrorCount());
        var result = excel.importData(List.of(row("R01", "P01"), row("R01", "P02")), true, "tester");
        assertEquals(2, result.getSuccessCount());
        verify(persistence).updateBatchById(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(
                item -> Long.valueOf(77L).equals(item.getId()) && "P01".equals(item.getPoolCode()))));
        verify(persistence).saveBatch(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(
                item -> item.getId() == null && "P02".equals(item.getPoolCode()))));
    }

    /**
     * 无效工序、资源池、主备枚举和缺少优先级均在保存前拒绝。
     */
    @Test
    void rejectsMissingReferencesAndInvalidPriority() {
        var badPriority = row("R01", "P01");
        badPriority.setPriorityFlag("OTHER");
        var missingPriority = row("R01", "P02");
        missingPriority.setPriorityFlag(null);
        var result = excel.importData(List.of(row("MISSING", "P01"), row("R02", "MISSING"), badPriority, missingPriority), false, "tester");
        assertEquals(4, result.getErrorCount());
        assertEquals(0, result.getSuccessCount());
        verify(persistence, never()).saveBatch(anyCollection());
    }

    /**
     * 主备枚举支持中文及编码导入，并按中文导出。
     *
     * @throws Exception 元数据读取失败时抛出
     */
    @Test
    void convertsPriorityEnumLabelsAndCodes() throws Exception {
        var field = RoutingResourcePoolExcel.class.getDeclaredField("priorityFlag");
        var annotation = field.getAnnotation(Excel.class);
        var converter = new EnumExcelConverter();
        assertEquals("MAIN", converter.importValue("主", field, annotation));
        assertEquals("BACK", converter.importValue("BACK", field, annotation));
        assertEquals("备", converter.exportValue("BACK", field, annotation));
        assertThrows(RuntimeException.class, () -> converter.importValue("无效", field, annotation));
    }

    /**
     * 创建必填业务编码导入行。
     *
     * @param routingCode 工序编码
     * @param poolCode 资源池编码
     * @return 关联导入行
     */
    private RoutingResourcePoolExcel row(String routingCode, String poolCode) {
        var row = new RoutingResourcePoolExcel();
        row.setRoutingCode(routingCode);
        row.setPoolCode(poolCode);
        row.setPriorityFlag("MAIN");
        return row;
    }
}
