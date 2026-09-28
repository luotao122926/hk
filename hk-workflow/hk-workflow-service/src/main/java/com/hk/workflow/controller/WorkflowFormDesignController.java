package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.workflow.domain.dto.WorkflowFormVersionDTO;
import com.hk.workflow.domain.form.WorkflowFormMetadata;
import com.hk.workflow.service.IWorkflowFormVersionService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 工作流表单设计接口。
 *
 * @author hk
 * @date 2026-09-28 11:14:38
 */
@RestController
@RequestMapping("/form")
public class WorkflowFormDesignController extends BaseController {

    @Resource
    private IWorkflowFormVersionService formVersionService;

    /**
     * 获取表单字段数据类型与组件能力。
     *
     * @return 后端支持的字段能力映射
     */
    @GetMapping("/field-capabilities")
    public AjaxResult<Object> fieldCapabilities() {
        return success(WorkflowFormMetadata.fieldCapabilities());
    }

    /**
     * 保存表单版本草稿。
     *
     * @param dto 草稿请求
     * @return 保存后的草稿
     */
    @PostMapping("/draft")
    public AjaxResult<Object> saveDraft(@Valid @RequestBody WorkflowFormVersionDTO dto) {
        return success(formVersionService.saveDraft(dto));
    }

    /**
     * 查询指定业务类型的表单版本。
     *
     * @param businessType 业务类型
     * @return 版本列表
     */
    @GetMapping("/versions")
    public AjaxResult<Object> versions(@RequestParam String businessType) {
        return success(formVersionService.selectVersionList(businessType));
    }

    /**
     * 查询表单版本详情。
     *
     * @param id 版本标识
     * @return 版本详情
     */
    @GetMapping("/versions/{id}")
    public AjaxResult<Object> detail(@PathVariable Long id) {
        return success(formVersionService.selectDetail(id));
    }
}
