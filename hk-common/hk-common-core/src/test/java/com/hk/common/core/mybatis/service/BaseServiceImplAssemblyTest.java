package com.hk.common.core.mybatis.service;

import com.github.pagehelper.Page;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 验证基础业务服务的关联批量查询、属性回填及分页保留行为。
 *
 * @author hk
 * @date 2026-10-19 16:30:00
 */
class BaseServiceImplAssemblyTest {

    /**
     * 通过接口代理批量查询，去重外键并保留原分页实例和总数。
     */
    @Test
    void queriesDistinctKeysInBatchesThroughProxyAndPreservesPage() {
        TestService<Map<String, Object>> service = new TestService<>();
        Page<Map<String, Object>> rows = new Page<>(2, 10);
        rows.setTotal(75);
        rows.addAll(List.of(row(2L), row(1L), row(2L), row(null), row(3L)));
        List<List<Long>> batches = new ArrayList<>();
        Lookup lookup = (Lookup) Proxy.newProxyInstance(Lookup.class.getClassLoader(), new Class<?>[]{Lookup.class},
                (proxy, method, arguments) -> {
                    @SuppressWarnings("unchecked")
                    Collection<Long> ids = (Collection<Long>) arguments[0];
                    batches.add(new ArrayList<>(ids));
                    return ids.stream().map(id -> Map.<String, Object>of("id", id, "name", "名称" + id)).toList();
                });

        assertThat(service.assembleRelatedData(rows, "groupId", lookup, "find", "id",
                Map.of("groupName", "name"), 2)).isSameAs(rows);

        assertThat(batches).containsExactly(List.of(2L, 1L), List.of(3L));
        assertThat(rows.getTotal()).isEqualTo(75);
        assertThat(rows.getPageNum()).isEqualTo(2);
        assertThat(rows).extracting(value -> value.get("groupName"))
                .containsExactly("名称2", "名称1", "名称2", "原值", "名称3");
    }

    /**
     * 空输入与全部为空的外键不执行关联查询。
     */
    @Test
    void skipsQueriesWithoutRowsOrKeys() {
        TestService<Map<String, Object>> service = new TestService<>();
        AtomicInteger calls = new AtomicInteger();
        Lookup lookup = ids -> {
            calls.incrementAndGet();
            return List.of();
        };
        assertThat(service.assembleRelatedData(null, "groupId", lookup, "find", "id",
                Map.of("groupName", "name"))).isNull();
        assertThat(service.assembleRelatedData(List.of(), "groupId", lookup, "find", "id",
                Map.of("groupName", "name"))).isEmpty();
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(null);
        rows.add(row(null));
        assertThat(service.assembleRelatedData(rows, "groupId", lookup, "find", "id",
                Map.of("groupName", "name"))).isSameAs(rows);
        assertThat(calls).hasValue(0);
    }

    /**
     * 默认每批最多查询五百个关联键，避免大集合生成过多条件。
     */
    @Test
    void usesDefaultBatchSize() {
        TestService<Map<String, Object>> service = new TestService<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (long id = 1; id <= 501; id++) {
            rows.add(row(id));
        }
        List<Integer> sizes = new ArrayList<>();
        Lookup lookup = ids -> {
            sizes.add(ids.size());
            return List.of();
        };
        service.assembleRelatedData(rows, "groupId", lookup, "find", "id", Map.of("groupName", "name"));
        assertThat(sizes).containsExactly(500, 1);
    }

    /**
     * 已查询集合可以填充继承属性，缺失关联记录保持原值，空字段值正常回填。
     */
    @Test
    void assemblesBeanPropertiesFromExistingResults() {
        TestService<View> service = new TestService<>();
        View matched = new View();
        matched.setGroupId(1L);
        matched.setGroupName("旧名称");
        View missing = new View();
        missing.setGroupId(2L);
        missing.setGroupName("原值");
        View related = new View();
        related.setGroupId(1L);
        related.setGroupName(null);
        List<View> rows = List.of(matched, missing);

        assertThat(service.assembleRelatedData(rows, "groupId", List.of(related), "groupId",
                Map.of("groupName", "groupName"))).isSameAs(rows);
        assertThat(matched.getGroupName()).isNull();
        assertThat(missing.getGroupName()).isEqualTo("原值");
    }

    /**
     * 重复关联键直接报错，避免静默选择记录，且不提前回填主记录。
     */
    @Test
    void rejectsDuplicateKeysBeforeAssembly() {
        TestService<Map<String, Object>> service = new TestService<>();
        List<Map<String, Object>> rows = List.of(row(1L));
        Lookup lookup = ids -> List.of(Map.of("id", 1L, "name", "甲"), Map.of("id", 1L, "name", "乙"));
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "groupId", lookup, "find", "id",
                Map.of("groupName", "name")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("重复关联键");
        assertThat(rows.get(0).get("groupName")).isEqualTo("原值");
    }

    /**
     * 后续批次失败时传播原异常，已查询批次不回填主数据。
     */
    @Test
    void propagatesQueryFailureWithoutPartialAssembly() {
        TestService<Map<String, Object>> service = new TestService<>();
        List<Map<String, Object>> rows = List.of(row(1L), row(2L));
        IllegalStateException failure = new IllegalStateException("查询失败");
        Lookup lookup = ids -> {
            if (ids.contains(2L)) {
                throw failure;
            }
            return List.of(Map.of("id", 1L, "name", "新名称"));
        };
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "groupId", lookup, "find", "id",
                Map.of("groupName", "name"), 1)).isSameAs(failure);
        assertThat(rows).extracting(value -> value.get("groupName")).containsOnly("原值");
    }

    /**
     * 返回空引用不能被当作查询成功且没有关联记录。
     */
    @Test
    void rejectsNullQueryResults() {
        TestService<Map<String, Object>> service = new TestService<>();
        Lookup lookup = ids -> null;
        assertThatThrownBy(() -> service.assembleRelatedData(List.of(row(1L)), "groupId", lookup, "find", "id",
                Map.of("groupName", "name"))).isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * 不合法的方法名、分批大小和属性映射明确报错。
     */
    @Test
    void rejectsInvalidQueryAndMappings() {
        TestService<Map<String, Object>> service = new TestService<>();
        Lookup lookup = ids -> List.of();
        List<Map<String, Object>> rows = List.of(row(1L));
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "groupId", lookup, "missing", "id",
                Map.of("groupName", "name"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "groupId", lookup, "find", "id",
                Map.of("groupName", "name"), 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "groupId", List.of(Map.of("id", 1L)), "id",
                Map.of("groupName", "missing"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "groupId", List.of(), "id",
                Map.of("groupId", "id"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "missing", lookup, "find", "id",
                Map.of("groupName", "name"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.assembleRelatedData(rows, "groupId", List.of(Map.of("otherId", 1L)), "id",
                Map.of("groupName", "name"))).isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * 构造可写的查询结果，便于验证关联字段回填。
     *
     * @param groupId 关联产品组标识
     * @return 查询结果数据
     */
    private static Map<String, Object> row(Long groupId) {
        Map<String, Object> row = new HashMap<>();
        row.put("groupId", groupId);
        row.put("groupName", "原值");
        return row;
    }

    /**
     * 用于验证公开接口代理的批量查询契约。
     *
     * @author hk
     * @date 2026-10-19 16:30:00
     */
    interface Lookup {

        /**
         * 根据关联标识批量查询。
         *
         * @param ids 去重后的关联标识
         * @return 关联数据集合
         */
        List<Map<String, Object>> find(Collection<Long> ids);
    }

    /**
     * 不依赖数据库的基础服务测试实现。
     *
     * @param <V> 测试查询结果类型
     * @author hk
     * @date 2026-10-19 16:30:00
     */
    private static class TestService<V> extends BaseServiceImpl<BatchMapper<Object>, Object, V> {
    }

    /**
     * 提供继承的关联标识属性。
     *
     * @author hk
     * @date 2026-10-19 16:30:00
     */
    private static class ParentView {

        /**
         * 关联产品组标识。
         */
        private Long groupId;

        /**
         * 获取关联产品组标识。
         *
         * @return 关联产品组标识
         */
        public Long getGroupId() {
            return groupId;
        }

        /**
         * 设置关联产品组标识。
         *
         * @param groupId 关联产品组标识
         */
        public void setGroupId(Long groupId) {
            this.groupId = groupId;
        }
    }

    /**
     * 验证可写 VO 与继承属性的组装。
     *
     * @author hk
     * @date 2026-10-19 16:30:00
     */
    private static class View extends ParentView {

        /**
         * 回填的产品组名称。
         */
        private String groupName;

        /**
         * 获取产品组名称。
         *
         * @return 产品组名称
         */
        public String getGroupName() {
            return groupName;
        }

        /**
         * 设置产品组名称。
         *
         * @param groupName 产品组名称
         */
        public void setGroupName(String groupName) {
            this.groupName = groupName;
        }
    }
}
