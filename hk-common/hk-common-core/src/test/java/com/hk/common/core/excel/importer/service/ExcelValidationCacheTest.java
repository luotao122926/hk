package com.hk.common.core.excel.importer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * 父类泛型校验数据直接传递及同一服务并发导入隔离测试。
 *
 * @author hk
 * @date 2026-10-29 12:00:00
 */
class ExcelValidationCacheTest {

    /**
     * 同批次各行直接引用业务对象和索引，不经过属性字典或二次复制。
     */
    @Test
    void sharesTypedDataWithinOneBatch() {
        ValidationData data = new ValidationData();
        data.getSources().put("key", "source");
        data.getExisting().put("key", "existing");
        data.getSourceGroups().put("key", List.of("first", "second"));
        var first = new ImportValidationContext<>(2, true, "admin", List.<String>of(), data);
        var second = new ImportValidationContext<>(3, true, "admin", List.<String>of(), data);
        assertSame(data, first.validationData());
        assertSame(first.validationData().getSources(), second.validationData().getSources());
        assertEquals("source", first.validationData().getSources().get("key"));
        assertEquals("existing", first.validationData().getExisting().get("key"));
        assertEquals("source", data.getSource("key", String.class));
        assertNull(data.getSource("missing", String.class));
        assertThrows(ClassCastException.class, () -> data.getSource("key", Long.class));
        assertEquals(List.of("first", "second"), data.getSourceGroup("key", String.class).toList());
        assertEquals(List.of(), data.getSourceGroup("missing", String.class).toList());
        assertEquals(List.of("first", "second"), first.validationData().getSourceGroups().get("key"));
        first.getUniqueCache("rule").put("same", 2);
        assertEquals(2, second.getUniqueCache("rule").get("same"));
        ValidationData other = new ValidationData();
        assertTrue(other.getSources().isEmpty());
        assertTrue(other.getExisting().isEmpty());
        var third = new ImportValidationContext<>(2, true, "admin", List.<String>of(), other);
        assertTrue(third.getUniqueCache("rule").isEmpty());
    }

    /**
     * 强制两个导入在预加载后交错执行，验证单例服务不串批次、不串唯一性缓存。
     *
     * @throws Exception 并发执行失败时抛出
     */
    @Test
    void isolatesConcurrentImportsOnTheSameService() throws Exception {
        CacheService service = new CacheService(new CyclicBarrier(2));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            service.validator = factory.getValidator();
            service.importLogService = mock(ImportLogService.class);
            var executor = Executors.newFixedThreadPool(2);
            try {
                var first = executor.submit(() -> service.importData(List.of("first"), true, "firstUser"));
                var second = executor.submit(() -> service.importData(List.of("second"), true, "secondUser"));
                var firstResult = first.get(15, TimeUnit.SECONDS);
                var secondResult = second.get(15, TimeUnit.SECONDS);
                assertEquals(1, firstResult.getSuccessCount());
                assertEquals(0, firstResult.getErrorCount());
                assertEquals(1, secondResult.getSuccessCount());
                assertEquals(0, secondResult.getErrorCount());
            } finally {
                executor.shutdownNow();
            }
        }
    }

    /**
     * 通过真实导入入口验证批次状态隔离的轻量策略。
     *
     * @author hk
     * @date 2026-10-29 12:00:00
     */
    private static class CacheService extends AbstractExcelService<String, String, IService<String>> {

        /**
         * 同步两个测试导入到缓存已发布的位置。
         */
        private final CyclicBarrier barrier;

        /**
         * 创建测试策略。
         *
         * @param barrier 并发同步屏障，不并发时为空
         */
        private CacheService(CyclicBarrier barrier) {
            this.barrier = barrier;
        }

        /**
         * 测试流程禁止访问数据库。
         *
         * @return 不返回数据库服务
         */
        @Override
        protected IService<String> getService() {
            throw new UnsupportedOperationException("测试不访问数据库");
        }

        /**
         * 保留测试输入。
         *
         * @param source 测试输入
         * @return 测试输入
         */
        @Override
        protected String convertToPersistence(String source) {
            return source;
        }

        /**
         * 保留测试输出。
         *
         * @param source 测试输出
         * @return 测试输出
         */
        @Override
        protected String convertToExcel(String source) {
            return source;
        }

        /**
         * 获取测试持久化模型。
         *
         * @return 字符串类型
         */
        @Override
        protected Class<String> getPersistenceClass() {
            return String.class;
        }

        /**
         * 获取测试导入模型。
         *
         * @return 字符串类型
         */
        @Override
        public Class<String> getEntityClass() {
            return String.class;
        }

        /**
         * 提供空导出结果。
         *
         * @param query 测试查询
         * @return 空列表
         */
        @Override
        protected List<String> selectPersistenceData(String query) {
            return List.of();
        }

        /**
         * 获取测试业务编码。
         *
         * @return 测试业务编码
         */
        @Override
        public String getBusinessType() {
            return "cacheTest";
        }

        /**
         * 获取测试工作表名称。
         *
         * @return 工作表名称
         */
        @Override
        public String getSheetName() {
            return "缓存隔离";
        }

        /**
         * 使用同名关联键发布不同批次数据，并等待另一批次完成发布。
         *
         * @param dataList       批次数据
         * @param updateSupport  是否支持更新
         * @param operName       操作人
         * @param validationData 当前批次强类型数据
         */
        @Override
        protected void prepareValidation(List<String> dataList, boolean updateSupport, String operName,
                                         ValidationData validationData) {
            validationData.getSources().put("shared", dataList.get(0));
            validationData.getExisting().put("shared", operName);
            try {
                barrier.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(ex);
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        }

        /**
         * 验证缓存来自当前批次和当前操作人，批内唯一性键也应互相隔离。
         *
         * @param item    当前行
         * @param context 当前批次上下文
         * @param errors  校验错误
         */
        @Override
        protected void validateFieldLegal(String item, ImportValidationContext<String> context,
                                          List<String> errors) {
            assertEquals(item, context.validationData().getSources().get("shared"));
            assertEquals(context.operName(), context.validationData().getExisting().get("shared"));

        }

        /**
         * 使用相同校验值验证并发导入的统一缓存键不会串批次。
         *
         * @param item    当前行
         * @param context 当前批次上下文
         * @return 固定的批内唯一值
         */
        @Override
        protected Object getBatchUniqueValue(String item,
                                             ImportValidationContext<String> context) {
            return "sameValue";
        }

        /**
         * 测试中无需持久化。
         *
         * @param dataList      已通过校验的数据
         * @param updateSupport 是否支持更新
         * @param operName      操作人
         */
        @Override
        protected void saveData(List<String> dataList, boolean updateSupport, String operName) {
        }
    }
}
