package com.hk.workflow.domain.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 流程版本发布请求。
 *
 * @param processVersionId 流程草稿版本标识
 * @param processVersion   流程草稿期望版本
 * @param formVersion      绑定表单版本的期望版本
 * @param definitionCode   流程定义稳定编码
 * @param versionNo        待发布流程的业务版本号
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public record WorkflowProcessPublishDTO(
        Long processVersionId,
        @NotNull Integer processVersion,
        @NotNull Integer formVersion,
        String definitionCode,
        Integer versionNo) {
}
