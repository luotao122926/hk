package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.workflow.service.design.WorkflowDesignPackagePublishService;
import com.hk.workflow.domain.assignee.ApprovalAssigneeRuleRegistry;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.dto.DesignPackagePublishDTO;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 工作流流程设计与联合发布接口。
 *
 * @author hk
 * @date 2026-09-28 11:14:38
 */
@RestController
@RequestMapping("/process-design")
public class WorkflowProcessDesignController extends BaseController {

    @Resource
    private IWorkflowProcessVersionService processVersionService;

    @Resource
    private WorkflowDesignPackagePublishService publishService;

    @Resource
    private ApprovalAssigneeRuleRegistry approvalRuleRegistry;

    /**
     * 保存流程版本草稿。
     *
     * @param dto 草稿请求
     * @return 保存后的草稿
     */
    @PostMapping("/draft")
    public AjaxResult<Object> saveDraft(@Valid @RequestBody WorkflowProcessVersionDTO dto) {
        return success(processVersionService.saveDraft(dto));
    }

    /**
     * 查询指定业务类型的流程版本。
     *
     * @param businessType 业务类型
     * @return 版本列表
     */
    @GetMapping("/versions")
    public AjaxResult<Object> versions(@RequestParam String businessType) {
        return success(processVersionService.selectVersionList(businessType));
    }

    /**
     * 查询流程版本详情。
     *
     * @param id 版本标识
     * @return 版本详情
     */
    @GetMapping("/versions/{id}")
    public AjaxResult<Object> detail(@PathVariable Long id) {
        return success(processVersionService.selectDetail(id));
    }

    /**
     * 联合发布表单和流程版本。
     *
     * @param dto 联合发布请求
     * @return 操作结果
     */
    @PostMapping("/publish")
    public AjaxResult<Object> publish(@Valid @RequestBody DesignPackagePublishDTO dto) {
        publishService.publish(dto);
        return success();
    }

    /**
     * 查询中心工作流内置审批人规则目录。
     *
     * @return 审批人规则目录
     */
    @GetMapping("/approval-rules")
    public AjaxResult<Object> approvalRules() {
        return success(approvalRuleRegistry.descriptors());
    }
}
