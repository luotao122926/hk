package com.hk.common.core.excel.importer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 多关联缓存共享、类型约束及同一服务并发导入隔离测试。
 *
 * @author hk
 * @date 2026-10-29 12:00:00
 */
class ExcelValidationCacheTest {

    /**
     * 父类统一编码比较规则，兼容空值、大小写及尾部空白，并保留有意义的前导空白。
     */
    @Test
    void normalizesImportKeysConsistently() {
        DefaultService service = new DefaultService(mock(IService.class));
        assertEquals("", service.normalize(null));
        assertEquals("item", service.normalize("ITEM \t"));
        assertEquals(" item", service.normalize(" ITEM "));
        assertEquals("", service.normalize(" \t"));
    }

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
     * 默认转换正确区分模型与持久化类型，代理调用保持泛型和业务元数据有效。
     */
    @Test
    void resolvesTypesAndDefaultConversionsThroughProxy() {
        DefaultService target = new DefaultService(mock(IService.class));
        ProxyFactory factory = new ProxyFactory(target);
        factory.setProxyTargetClass(true);
        DefaultService service = DefaultService.class.cast(factory.getProxy());
        assertSame(BaseDTO.class, service.getEntityClass());
        assertSame(BaseEntity.class, target.getPersistenceClass());
        assertEquals("defaults", service.getBusinessType());
        assertEquals("默认策略", service.getSheetName());

        BaseDTO source = new BaseDTO();
        source.setRemark(PRIMARY);
        BaseEntity entity = target.convertToPersistence(source);
        assertEquals(PRIMARY, entity.getRemark());
        assertEquals(PRIMARY, target.convertToExcel(entity).getRemark());
        assertNull(target.convertToPersistence(null));
        assertNull(target.convertToExcel(null));
    }

    /**
     * 标准唯一性校验支持字符串主键回填、重复报错和未命中放行，不查询数据库或混入批内校验。
     */
    @Test
    void validatesExistingKeysAndAssignsDefaultId() {
        IService<BaseEntity> persistence = mock(IService.class);
        DefaultService service = new DefaultService(persistence);
        BaseEntity entity = new BaseEntity();
        entity.setRemark(PRIMARY);
        var batch = new ImportValidationContext<>(0, true, "admin", List.of(entity));
        batch.getCache(EXISTING, String.class).put(PRIMARY, "42");
        var update = new ImportValidationContext<>(2, true, "admin", List.of(entity), batch);
        List<String> errors = new ArrayList<>();
        service.validateUniqueness(entity, update, errors);
        assertEquals(42L, entity.getId());
        assertTrue(errors.isEmpty());

        entity.setId(null);
        var insert = new ImportValidationContext<>(2, false, "admin", List.of(entity), batch);
        service.validateUniqueness(entity, insert, errors);
        assertEquals(List.of("数据已存在"), errors);
        assertNull(entity.getId());
        errors.clear();
        entity.setRemark(SECONDARY);
        service.validateUniqueness(entity, update, errors);
        assertTrue(errors.isEmpty());
        assertNull(entity.getId());
        service.validateBatchUnique(entity, update, errors);
        assertTrue(errors.isEmpty());
        verifyNoInteractions(persistence);
    }

    /**
     * 没有预加载需求的策略直接使用父类空实现，不访问数据库且不同批次互相隔离。
     */
    @Test
    void usesOptionalPreparationWithoutSubclassOverride() {
        IService<BaseEntity> persistence = mock(IService.class);
        DefaultService service = new DefaultService(persistence);
        ImportValidationContext<BaseEntity> first = new ImportValidationContext<>(0, true, "admin", List.of());
        ImportValidationContext<BaseEntity> second = new ImportValidationContext<>(0, true, "admin", List.of());
        service.prepareValidation(first);
        service.prepareValidation(second);
        first.getCache(EXISTING, String.class).put(PRIMARY, "42");
        assertTrue(second.getCache(EXISTING, String.class).isEmpty());
        verifyNoInteractions(persistence);
    }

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
     * 验证父类默认类型解析、模型转换及标准唯一性校验的最小业务策略。
     *
     * @author hk
     * @date 2026-10-30 10:30:00
     */
    public static class DefaultService extends AbstractExcelService<BaseDTO, BaseEntity> {

        /**
         * 注册最小业务策略。
         *
         * @param service 测试持久化服务
         */
        public DefaultService(IService<BaseEntity> service) {
            super(service, "defaults", "默认策略");
        }

        /**
         * 测试不执行导出查询。
         *
         * @param query 导出查询条件
         * @return 空集合
         */
        @Override
        protected List<BaseEntity> selectPersistenceData(BaseEntity query) {
            return List.of();
        }

        /**
         * 使用备注作为测试唯一键。
         *
         * @param item 当前实体
         * @param context 当前导入批次
         * @return 测试唯一键
         */
        @Override
        protected Object getBatchUniqueValue(BaseEntity item, ImportValidationContext<BaseEntity> context) {
            return item.getRemark();
        }
    }

    /**
     * 通过真实导入入口验证批次状态隔离的轻量策略。
     *
     * @author hk
     * @date 2026-10-29 12:00:00
     */
    private static class CacheService extends AbstractExcelService<String, BaseEntity> {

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
            super(mock(IService.class), "cacheTest", "缓存隔离");
            this.barrier = barrier;
        }

        /**
         * 将测试输入封装为基础实体。
         *
         * @param source 测试输入
         * @return 承载测试输入的基础实体
         */
        @Override
        protected BaseEntity convertToPersistence(String source) {
            BaseEntity entity = new BaseEntity();
            entity.setRemark(source);
            return entity;
        }

        /**
         * 保留测试输出。
         *
         * @param source 测试输出
         * @return 测试输出
         */
        @Override
        protected String convertToExcel(BaseEntity source) {
            return source.getRemark();
        }

        /**
         * 提供空导出结果。
         *
         * @param query 测试查询
         * @return 空列表
         */
        @Override
        protected List<BaseEntity> selectPersistenceData(BaseEntity query) {
            return List.of();
        }

        /**
         * 使用同名关联键发布不同批次数据，并等待另一批次完成发布。
         *
         * @param context 当前导入批次上下文
         */
        @Override
        protected void prepareValidation(ImportValidationContext<BaseEntity> context) {
            context.getCache(SOURCES, String.class).put("shared", context.dataList().get(0).getRemark());
            context.getCache(EXISTING, String.class).put("shared", context.operName());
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
        protected void validateFieldLegal(BaseEntity item, ImportValidationContext<BaseEntity> context,
                                          List<String> errors) {
            assertEquals(item.getRemark(), context.getCache(SOURCES, String.class).get("shared"));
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
        protected Object getBatchUniqueValue(BaseEntity item,
                                             ImportValidationContext<BaseEntity> context) {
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
        protected void saveData(List<BaseEntity> dataList, boolean updateSupport, String operName) {
        }
    }

}
