package com.hk.workflow.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 表单与流程设计包联合发布请求。
 *
 * @param businessType       业务类型
 * @param formVersionId      表单草稿版本标识
 * @param processVersionId   流程草稿版本标识
 * @param businessVersion    业务类型期望版本
 * @param formVersion        表单草稿期望版本
 * @param processVersion     流程草稿期望版本
 * @param currentFormVersionId 当前已发布表单版本指针
 * @param currentProcessVersionId 当前已发布流程版本指针
 * @author hk
 * @date 2026-09-21 18:30:00
 */
public record DesignPackagePublishDTO(
        @NotBlank String businessType,
        @NotNull Long formVersionId,
        @NotNull Long processVersionId,
        @NotNull Integer businessVersion,
        @NotNull Integer formVersion,
        @NotNull Integer processVersion,
        Long currentFormVersionId,
        Long currentProcessVersionId) {
}
