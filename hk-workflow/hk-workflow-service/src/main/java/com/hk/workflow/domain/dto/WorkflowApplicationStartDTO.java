package com.hk.workflow.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

/**
 * 工作流页面直接发起申请请求。
 *
 * @param processVersionId  已发布流程版本标识
 * @param requestId         提交幂等标识
 * @param title             申请标题
 * @param formData          表单数据
 * @param displayData       表单展示值
 * @param starterSelections 发起人选人结果
 * @author hk
 * @date 2026-10-09
 */
public record WorkflowApplicationStartDTO(
        @NotNull Long processVersionId,
        @NotBlank @Size(max = 64) String requestId,
        @Size(max = 200) String title,
        Map<String, Object> formData,
        Map<String, Object> displayData,
        Map<String, List<String>> starterSelections) {
}
