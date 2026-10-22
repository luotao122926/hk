package com.hk.workflow.client.support;

import com.alibaba.fastjson2.JSON;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.vo.UserVO;
import com.hk.system.api.model.LoginUser;
import com.hk.workflow.core.annotation.WorkflowField;
import com.hk.workflow.core.command.WorkflowSubmitCommand;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

/**
 * 工作流提交请求的数据对象解析测试。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
class WorkflowSubmitRequestFactoryTest {

    /**
     * 验证父类泛型不会丢失实际业务对象及其继承字段上的注解。
     */
    @Test
    void shouldCollectRuntimeSubclassFieldsWithoutTypeToken() {
        WorkflowSubmitCommand<BaseData> command = WorkflowSubmitCommand.<BaseData>builder()
                .businessType("purchase")
                .businessId("PO-1")
                .data(new PurchaseData())
                .build();
        LoginUser user = new LoginUser();
        user.setUserid(100L);
        user.setUsername("测试用户");
        user.setSysUser(new UserVO());
        WorkflowSubmitRequestFactory factory = new WorkflowSubmitRequestFactory(new WorkflowDataCollector());

        try (var security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getLoginUser).thenReturn(user);

            var request = factory.create(command);

            assertEquals("PURCHASE", request.businessType());
            assertEquals("100", request.applicantId());
            assertEquals("测试用户", request.applicantName());
            assertEquals(Map.of("title", "采购申请", "supplier", "供应商"), JSON.parseObject(request.dataJson()));
            assertEquals(2, request.fields().size());
            assertEquals("供应商", request.fields().stream()
                    .filter(field -> field.key().equals("supplier"))
                    .map(WorkflowFieldDefinition::label).findFirst().orElseThrow());
            assertEquals("标题", request.fields().stream()
                    .filter(field -> field.key().equals("title"))
                    .map(WorkflowFieldDefinition::label).findFirst().orElseThrow());
        }
    }

    /**
     * 验证未提供数据对象时返回业务错误，而不是空指针错误。
     */
    @Test
    void shouldRejectMissingData() {
        WorkflowSubmitCommand<BaseData> command = WorkflowSubmitCommand.<BaseData>builder()
                .businessType("PURCHASE")
                .businessId("PO-1")
                .build();
        LoginUser user = new LoginUser();
        user.setSysUser(new UserVO());
        WorkflowSubmitRequestFactory factory = new WorkflowSubmitRequestFactory(new WorkflowDataCollector());

        try (var security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getLoginUser).thenReturn(user);

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> factory.create(command));

            assertEquals("工作流数据不能为空", exception.getMessage());
        }
    }

    /**
     * 通用业务数据测试对象。
     *
     * @author hk
     * @date 2026-10-13 11:26:00
     */
    private static class BaseData {

        /**
         * 申请标题。
         */
        @WorkflowField(name = "标题")
        private final String title = "采购申请";
    }

    /**
     * 含有独立字段注解的采购业务测试对象。
     *
     * @author hk
     * @date 2026-10-13 11:26:00
     */
    private static final class PurchaseData extends BaseData {

        /**
         * 供应商名称。
         */
        @WorkflowField(name = "供应商")
        private final String supplier = "供应商";
    }
}
