package com.hk.workflow.client.support;

import com.hk.workflow.core.annotation.WorkflowField;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 工作流数据采集器测试。
 *
 * @author hk
 * @date 2026-10-13 09:56:00
 */
class WorkflowDataCollectorTest {

    /**
     * 验证通过业务对象实际类型读取字段注解和值。
     */
    @Test
    void shouldExtractAnnotatedDataUsingRuntimeType() {
        WorkflowDataCollector collector = new WorkflowDataCollector();
        SampleData data = new SampleData("采购申请");

        var fields = collector.describe(data.getClass());
        var values = collector.extract(data);

        assertEquals("title", fields.get(0).key());
        assertEquals("采购申请", values.get("title"));
    }

    /**
     * 测试用的带注解业务数据。
     *
     * @author hk
     * @date 2026-10-13 09:56:00
     */
    private static final class SampleData {

        /**
         * 申请标题。
         */
        @WorkflowField(key = "title", name = "标题")
        private final String title;

        /**
         * 创建测试数据。
         *
         * @param title 申请标题
         */
        private SampleData(String title) {
            this.title = title;
        }
    }
}
