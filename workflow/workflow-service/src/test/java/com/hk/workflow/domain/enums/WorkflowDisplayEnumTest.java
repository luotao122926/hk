package com.hk.workflow.domain.enums;

import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 验证公共枚举工厂能发现工作流中文展示枚举。
 *
 * @author hk
 * @date 2026-10-09 17:00:00
 */
class WorkflowDisplayEnumTest {

    /**
     * 验证公共枚举端点使用的缓存包含中文标签，申请状态编码与核心契约一致。
     */
    @Test
    void shouldExposeWorkflowLabelsThroughCommonEnumFactory() {
        CommonEnumFactory factory = new CommonEnumFactory();
        factory.init();
        assertEquals(Arrays.stream(WorkflowApplicationStatus.values()).map(Enum::name).toList(),
                factory.getByName("WorkflowApplicationStatusEnum").stream().map(BaseCodeEnum::getCode).toList());
        for (String name : new String[]{"WorkflowApplicationStatusEnum", "WorkflowVersionStatus",
                "WorkflowOutboxStatus", "WorkflowBusinessTypeEnum"}) {
            assertFalse(factory.getByName(name).isEmpty());
            for (BaseCodeEnum value : factory.getByName(name)) {
                assertFalse(value.getValue().matches("[A-Z_]+"));
                assertEquals("String", value.getValueType());
            }
        }
    }
}
