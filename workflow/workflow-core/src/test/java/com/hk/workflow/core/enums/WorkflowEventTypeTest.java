package com.hk.workflow.core.enums;

import com.hk.common.core.common.factory.CommonEnumFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证工作流事件类型可通过公共枚举工厂发现且编码保持兼容。
 *
 * @author hk
 * @date 2026-11-03 12:00:00
 */
class WorkflowEventTypeTest {

    /**
     * 公共枚举查询返回全部事件及中文名称。
     */
    @Test
    void discoversWorkflowEventsWithoutChangingCodes() {
        CommonEnumFactory factory = new CommonEnumFactory();
        factory.init();
        assertEquals(WorkflowEventType.values().length, factory.getByName("WorkflowEventType").size());
        for (WorkflowEventType event : WorkflowEventType.values()) {
            assertEquals(event.name(), event.getCode());
            assertEquals("String", event.getValueType());
        }
        assertEquals("流程已通过", WorkflowEventType.PROCESS_APPROVED.getValue());
    }
}
