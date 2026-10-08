package com.hk.workflow.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.convert.WorkflowBusinessDefinitionConvert;
import com.hk.workflow.mapper.WorkflowFormVersionMapper;
import com.hk.workflow.mapper.WorkflowProcessVersionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

/**
 * 工作流业务定义服务测试。
 *
 * @author hk
 * @date 2026-10-08 10:26:17
 */
class WorkflowBusinessDefinitionServiceImplTest {

    private WorkflowBusinessDefinitionServiceImpl service;

    /**
     * 创建业务类型枚举校验测试上下文。
     */
    @BeforeEach
    void setUp() {
        service = new WorkflowBusinessDefinitionServiceImpl(
                mock(WorkflowBusinessDefinitionConvert.class),
                mock(WorkflowFormVersionMapper.class),
                mock(WorkflowProcessVersionMapper.class));
    }

    /**
     * 验证后端枚举中存在业务类型编码时允许保存。
     */
    @Test
    void shouldAcceptConfiguredBusinessType() {
        assertDoesNotThrow(() -> validateBusinessType("PURCHASE"));
    }

    /**
     * 验证业务类型编码不在后端枚举中时返回明确业务异常。
     */
    @Test
    void shouldRejectUnconfiguredBusinessType() {
        ServiceException exception = assertThrows(
                ServiceException.class, () -> validateBusinessType("UNKNOWN"));

        assertEquals("业务类型编码不受支持: UNKNOWN", exception.getMessage());
    }

    /**
     * 验证空业务类型编码被拒绝。
     */
    @Test
    void shouldRejectBlankBusinessType() {
        ServiceException exception = assertThrows(
                ServiceException.class, () -> validateBusinessType(" "));

        assertEquals("业务类型编码不能为空", exception.getMessage());
    }

    /**
     * 调用服务内部的业务类型枚举校验。
     *
     * @param businessType 业务类型编码
     */
    private void validateBusinessType(String businessType) {
        ReflectionTestUtils.invokeMethod(service, "validateBusinessType", businessType);
    }
}
