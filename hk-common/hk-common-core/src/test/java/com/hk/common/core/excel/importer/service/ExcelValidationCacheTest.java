package com.hk.common.core.excel.importer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * 多关联缓存共享、类型约束及同一服务并发导入隔离测试。
 *
 * @author hk
 * @date 2026-10-29 12:00:00
 */
class ExcelValidationCacheTest {

    /**
     * 主要业务关联缓存名称。
     */
    private static final String PRIMARY = "primary";

    /**
     * 同类型的另一业务关联缓存名称。
     */
    private static final String SECONDARY = "secondary";

    /**
     * 不同类型的关联缓存名称。
     */
    private static final String CODES = "codes";

    /**
     * 多个同类型和不同类型关联集合按名称独立存放，同批次各行共享原始对象。
     */
    @Test
    void supportsMultipleNamedAssociations() {
        ImportValidationContext<String> batch = new ImportValidationContext<>(0, true, "admin", List.of());
        BaseEntity primary = new BaseEntity();
        primary.setId(1L);
        BaseEntity secondary = new BaseEntity();
        secondary.setId(2L);
        batch.getCache(PRIMARY, BaseEntity.class).put("same", primary);
        batch.getCache(SECONDARY, BaseEntity.class).put("same", secondary);
        batch.getCache(CODES, String.class).put("same", "code");

        var row = new ImportValidationContext<>(2, true, "admin", List.<String>of(), batch);
        assertSame(primary, row.getCache(PRIMARY, BaseEntity.class).get("same"));
        assertSame(secondary, row.getCache(SECONDARY, BaseEntity.class).get("same"));
        assertEquals("code", row.getCache(CODES, String.class).get("same"));
        assertSame(batch.getCache(PRIMARY, BaseEntity.class), row.getCache(PRIMARY, BaseEntity.class));
        assertSame(batch.getCache(SECONDARY, BaseEntity.class), row.getCache(SECONDARY, BaseEntity.class));
        assertNotSame(row.getCache(PRIMARY, BaseEntity.class), row.getCache(SECONDARY, BaseEntity.class));
    }

    /**
     * 空缓存同样绑定类型，行上下文不能用其他类型重新读取同名缓存。
     */
    @Test
    void rejectsConflictingCacheTypesAcrossRows() {
        ImportValidationContext<String> batch = new ImportValidationContext<>(0, true, "admin", List.of());
        batch.getCache(PRIMARY, BaseEntity.class);
        var row = new ImportValidationContext<>(2, true, "admin", List.<String>of(), batch);

        assertThrows(IllegalArgumentException.class, () -> row.getCache(PRIMARY, String.class));
        assertTrue(row.getCache(PRIMARY, BaseEntity.class).isEmpty());
    }

    /**
     * 拒绝没有业务名称或值类型的缓存请求。
     */
    @Test
    void rejectsMissingCacheNamesAndTypes() {
        ImportValidationContext<String> batch = new ImportValidationContext<>(0, true, "admin", List.of());
        assertThrows(IllegalArgumentException.class, () -> batch.getCache(" ", String.class));
        assertThrows(IllegalArgumentException.class, () -> batch.getCache(null, String.class));
        assertThrows(NullPointerException.class, () -> batch.getCache(PRIMARY, null));
    }

    /**
     * 同批次各行直接引用业务对象和索引，不经过属性字典或二次复制。
     */
    @Test
    void sharesTypedDataWithinOneBatch() {
        ImportValidationContext<String> data = new ImportValidationContext<>(0, true, "admin", List.of());
        data.getCache(SOURCES, String.class).put("key", "source");
        data.getCache(EXISTING, String.class).put("key", "existing");
        var first = new ImportValidationContext<>(2, true, "admin", List.<String>of(), data);
        var second = new ImportValidationContext<>(3, true, "admin", List.<String>of(), data);
        assertSame(data.getCache(SOURCES, String.class), first.getCache(SOURCES, String.class));
        assertSame(first.getCache(SOURCES, String.class), second.getCache(SOURCES, String.class));
        assertEquals("source", first.getCache(SOURCES, String.class).get("key"));
        assertEquals("existing", first.getCache(EXISTING, String.class).get("key"));
        String source = data.getCache(SOURCES, String.class).get("key");
        assertEquals("source", source);
        assertNull(data.getCache(SOURCES, String.class).get("missing"));
        first.getUniqueCache("rule").put("same", 2);
        assertEquals(2, second.getUniqueCache("rule").get("same"));
        ImportValidationContext<String> other = new ImportValidationContext<>(0, true, "admin", List.of());
        assertTrue(other.getCache(SOURCES, String.class).isEmpty());
        assertTrue(other.getCache(EXISTING, String.class).isEmpty());
        var third = new ImportValidationContext<>(2, true, "admin", List.<String>of(), other);
        assertTrue(third.getUniqueCache("rule").isEmpty());
    }

    /**
     * 完整记录直接保存业务对象，行上下文不复制或序列化关联数据。
     */
    @Test
    void preservesBusinessObjects() {
        ImportValidationContext<String> batch =
                new ImportValidationContext<>(0, true, "admin", List.of());
        BaseEntity source = new BaseEntity();
        source.setId(42L);
        batch.getCache(SOURCES, BaseEntity.class).put("source", source);
        batch.getCache(EXISTING, BaseEntity.class).put("existing", source);
        batch.getCache(REFERENCES, BaseEntity.class).put("reference", source);

        var row = new ImportValidationContext<>(2, true, "admin", List.<String>of(), batch);
        assertSame(source, row.getCache(SOURCES, BaseEntity.class).get("source"));
        assertSame(source, row.getCache(EXISTING, BaseEntity.class).get("existing"));
        assertSame(source, row.getCache(REFERENCES, BaseEntity.class).get("reference"));
        source.setId(43L);
        assertEquals(43L, row.getCache(SOURCES, BaseEntity.class).get("source").getId());
    }

    /**
     * 只保存存在标识的缓存使用字符串主键，无需将完整实体放入缓存。
     */
    @Test
    void storesPrimaryKeyOnlyAsString() {
        ImportValidationContext<String> batch =
                new ImportValidationContext<>(0, true, "admin", List.of());
        Map<String, String> existing = batch.getCache(EXISTING, String.class);
        existing.put("BOM-1", String.valueOf(42L));

        var row = new ImportValidationContext<>(2, true, "admin", List.<String>of(), batch);
        assertEquals("42", row.getCache(EXISTING, String.class).get("BOM-1"));
        assertNull(row.getCache(EXISTING, String.class).get("missing"));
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
    private static class CacheService extends AbstractExcelService<String, String> {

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
         * @return 本批次独享的强类型数据
         */
        @Override
        protected ImportValidationContext<String> prepareValidation(List<String> dataList, boolean updateSupport, String operName) {
            ImportValidationContext<String> validationData = new ImportValidationContext<>(0, updateSupport, operName, dataList);
            validationData.getCache(SOURCES, String.class).put("shared", dataList.get(0));
            validationData.getCache(EXISTING, String.class).put("shared", operName);
            try {
                barrier.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(ex);
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
            return validationData;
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
            assertEquals(item, context.getCache(SOURCES, String.class).get("shared"));
            assertEquals(context.operName(), context.getCache(EXISTING, String.class).get("shared"));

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
