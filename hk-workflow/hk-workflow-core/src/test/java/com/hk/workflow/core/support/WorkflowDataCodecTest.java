package com.hk.workflow.core.support;

import com.hk.workflow.core.constant.WorkflowDataConstants;
import com.hk.workflow.core.enums.WorkflowDataNodeType;
import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.core.enums.WorkflowDisplayType;
import com.hk.workflow.core.enums.WorkflowSourceType;
import com.hk.workflow.core.model.WorkflowDataNode;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.model.WorkflowFieldOption;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 工作流字段快照转换的顺序、递归结构及校验边界测试。
 *
 * @author hk
 * @date 2026-10-13 16:17:07
 */
class WorkflowDataCodecTest {

    /**
     * 验证字段稳定排序并分别生成规范化存储值与展示值。
     */
    @Test
    void shouldPreserveOrderAndScalarDisplayValues() {
        WorkflowFieldDefinition amount = new WorkflowFieldDefinition("amount", "金额", WorkflowDataType.NUMBER,
                WorkflowDisplayType.MONEY, null, null, false, false, false, null, 2, null, null);
        WorkflowFieldDefinition enabled = field("enabled", WorkflowDataType.BOOLEAN, 1, List.of());
        WorkflowFieldDefinition date = new WorkflowFieldDefinition("date", "日期", WorkflowDataType.DATE,
                null, null, null, false, false, false, "yyyy-MM", 2, null, null);
        WorkflowFieldDefinition time = field("time", WorkflowDataType.DATETIME, 3, List.of());
        List<WorkflowDataNode> nodes = WorkflowDataCodec.encode(List.of(amount, time, enabled, date),
                Map.of("amount", 1234.5, "enabled", true, "date", "2026-10-13", "time", "2026-10-13T16:00:00"), null);

        assertEquals(List.of("enabled", "amount", "date", "time"),
                nodes.stream().map(node -> node.field().key()).toList());
        assertEquals(Map.of("amount", new BigDecimal("1234.5"), "enabled", true,
                "date", "2026-10-13", "time", "2026-10-13 16:00:00"), WorkflowDataCodec.decode(nodes, false));
        assertEquals(Map.of("amount", "￥1,234.50", "enabled", "是",
                "date", "2026-10", "time", "2026-10-13 16:00:00"), WorkflowDataCodec.decode(nodes, true));
        assertSame(amount, nodes.get(1).field());
        assertThrows(UnsupportedOperationException.class, () -> nodes.clear());
    }

    /**
     * 验证多个明细行与嵌套对象复用字段契约后仍保持独立的数据和展示值。
     */
    @Test
    void shouldEncodeNestedDatasetAndObjectValues() {
        WorkflowFieldDefinition name = field("name", WorkflowDataType.STRING, 0, List.of());
        WorkflowFieldDefinition person = field("person", WorkflowDataType.OBJECT, 1, List.of(name));
        WorkflowFieldDefinition user = new WorkflowFieldDefinition("user", "办理人", WorkflowDataType.STRING,
                null, WorkflowSourceType.BUSINESS, "users", false, false, false, null, 0, null, null);
        WorkflowFieldDefinition rows = field("rows", WorkflowDataType.DATASET, 0, List.of(person, user));
        List<Map<String, Object>> data = List.of(
                Map.of("person", Map.of("name", "采购一"), "user", "100"),
                Map.of("person", Map.of("name", "采购二"), "user", "101"));
        List<Map<String, Object>> display = List.of(Map.of("user", "用户一"), Map.of("user", "用户二"));

        List<WorkflowDataNode> nodes = WorkflowDataCodec.encode(List.of(rows), Map.of("rows", data), Map.of("rows", display));

        assertEquals(Map.of("rows", data), WorkflowDataCodec.decode(nodes, false));
        assertEquals(Map.of("rows", List.of(
                Map.of("person", Map.of("name", "采购一"), "user", "用户一"),
                Map.of("person", Map.of("name", "采购二"), "user", "用户二"))), WorkflowDataCodec.decode(nodes, true));
        for (WorkflowDataNode row : nodes.get(0).children()) {
            assertEquals(WorkflowDataNodeType.ROW.name(), row.nodeType());
            assertEquals(List.of("user", "person"), row.children().stream().map(node -> node.field().key()).toList());
            assertSame(user, row.children().get(0).field());
        }
    }

    /**
     * 验证枚举多选仍然按实际值转换展示名称，且拒绝未配置的选项。
     */
    @Test
    void shouldConvertMultipleEnumOptions() {
        WorkflowFieldDefinition statuses = new WorkflowFieldDefinition("statuses", "状态", WorkflowDataType.STRING,
                null, WorkflowSourceType.ENUM, "Status", true, false, false, null, 0,
                List.of(new WorkflowFieldOption("0", "启用"), new WorkflowFieldOption("1", "停用")), null);

        List<WorkflowDataNode> nodes = WorkflowDataCodec.encode(List.of(statuses),
                Map.of("statuses", List.of("1", "0")), Map.of("statuses", List.of("错误展示值")));

        assertEquals(List.of("1", "0"), nodes.get(0).storageValue());
        assertEquals(List.of("停用", "启用"), nodes.get(0).displayValue());
        assertEquals("下拉值不存在：状态", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(statuses), Map.of("statuses", List.of("2")), null)).getMessage());
    }

    /**
     * 验证空输入仍保留空字段、空对象和空明细容器。
     */
    @Test
    void shouldRetainOptionalEmptyStructures() {
        WorkflowFieldDefinition title = field("title", WorkflowDataType.STRING, 0, List.of());
        WorkflowFieldDefinition object = field("object", WorkflowDataType.OBJECT, 1, List.of(title));
        WorkflowFieldDefinition rows = field("rows", WorkflowDataType.DATASET, 2, List.of(title));

        List<WorkflowDataNode> nodes = WorkflowDataCodec.encode(List.of(title, object, rows), null, null);

        assertEquals(3, nodes.size());
        assertNull(nodes.get(0).storageValue());
        assertNull(nodes.get(1).storageValue());
        assertEquals(1, nodes.get(1).children().size());
        assertEquals(List.of(), nodes.get(2).children());
        assertEquals(List.of(), WorkflowDataCodec.decode(nodes, false).get("rows"));
        assertNull(WorkflowDataCodec.decode(nodes, false).get("object"));
    }

    /**
     * 验证未声明的字段优先于必填校验被拒绝，并检查每个明细行。
     */
    @Test
    void shouldRejectUnknownRootAndRowFields() {
        WorkflowFieldDefinition required = new WorkflowFieldDefinition("title", "标题", WorkflowDataType.STRING,
                null, null, null, false, true, false, null, 0, null, null);
        WorkflowFieldDefinition rows = field("rows", WorkflowDataType.DATASET, 0, List.of(required));

        assertEquals("提交数据包含未声明的字段", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(required), Map.of("unknown", "错误"), null)).getMessage());
        assertEquals("提交数据包含未声明的字段", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(rows),
                        Map.of("rows", List.of(Map.of("title", "正常"), Map.of("unknown", "错误"))), null)).getMessage());
        assertEquals("字段不能为空：标题", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(required), null, null)).getMessage());
    }

    /**
     * 验证即使明细为空，也会校验子字段重复和未解析的数据类型。
     */
    @Test
    void shouldValidateUnusedChildDefinitions() {
        WorkflowFieldDefinition title = field("title", WorkflowDataType.STRING, 0, List.of());
        WorkflowFieldDefinition duplicate = field("rows", WorkflowDataType.DATASET, 0, List.of(title, title));
        WorkflowFieldDefinition unresolved = field("rows", WorkflowDataType.DATASET, 0,
                List.of(field("value", WorkflowDataType.AUTO, 0, List.of())));

        assertThrows(IllegalArgumentException.class, () -> WorkflowDataCodec.encode(List.of(duplicate), null, null));
        assertThrows(IllegalArgumentException.class, () -> WorkflowDataCodec.encode(List.of(unresolved), null, null));
        assertThrows(IllegalArgumentException.class, () -> WorkflowDataCodec.validateDefinitions(List.of(duplicate)));
    }

    /**
     * 验证明细行数、数组类型、基础字段类型及关系展示值的限制不变。
     */
    @Test
    void shouldPreserveValueValidationLimits() {
        WorkflowFieldDefinition title = field("title", WorkflowDataType.STRING, 0, List.of());
        WorkflowFieldDefinition rows = field("rows", WorkflowDataType.DATASET, 0, List.of(title));
        List<Map<String, Object>> tooManyRows = new ArrayList<>();
        for (int i = 0; i <= WorkflowDataConstants.MAX_DATASET_ROWS; i++) {
            tooManyRows.add(Map.of());
        }
        assertEquals("子数据集最多1000行", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(rows), Map.of("rows", tooManyRows), null)).getMessage());
        assertEquals("子数据集必须是数组：rows", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(rows), Map.of("rows", Map.of()), null)).getMessage());
        assertEquals("字段类型或格式不正确：title", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(title), Map.of("title", 100), null)).getMessage());
        WorkflowFieldDefinition user = new WorkflowFieldDefinition("user", "办理人", WorkflowDataType.STRING,
                null, WorkflowSourceType.BUSINESS, "users", false, false, false, null, 0, null, null);
        assertEquals("缺少下拉显示名称：办理人", assertThrows(IllegalArgumentException.class,
                () -> WorkflowDataCodec.encode(List.of(user), Map.of("user", "100"), null)).getMessage());
    }

    /**
     * 验证字段数量和结构深度限制在预校验阶段继续生效。
     */
    @Test
    void shouldPreserveSchemaSizeAndDepthLimits() {
        List<WorkflowFieldDefinition> fields = new ArrayList<>();
        for (int i = 0; i <= WorkflowDataConstants.MAX_FIELDS_PER_LEVEL; i++) {
            fields.add(field("field" + i, WorkflowDataType.STRING, i, List.of()));
        }
        assertThrows(IllegalArgumentException.class, () -> WorkflowDataCodec.encode(fields, null, null));
        WorkflowFieldDefinition nested = field("value", WorkflowDataType.STRING, 0, List.of());
        for (int i = 0; i < WorkflowDataConstants.MAX_FIELD_DEPTH; i++) {
            nested = field("object" + i, WorkflowDataType.OBJECT, 0, List.of(nested));
        }
        WorkflowDataCodec.encode(List.of(nested), null, null);
        List<WorkflowFieldDefinition> tooDeep = List.of(field("root", WorkflowDataType.OBJECT, 0, List.of(nested)));
        assertThrows(IllegalArgumentException.class, () -> WorkflowDataCodec.encode(tooDeep, null, null));
    }

    /**
     * 创建无数据源且可为空的基础或结构字段。
     *
     * @param key 字段编码及测试名称
     * @param type 数据类型
     * @param order 展示顺序
     * @param children 子字段定义
     * @return 字段定义
     */
    private static WorkflowFieldDefinition field(String key, WorkflowDataType type, int order,
                                                  List<WorkflowFieldDefinition> children) {
        return new WorkflowFieldDefinition(key, key, type, null, null, null,
                false, false, false, null, order, null, children);
    }
}
