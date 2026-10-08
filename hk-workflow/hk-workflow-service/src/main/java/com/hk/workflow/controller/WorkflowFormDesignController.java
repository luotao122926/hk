package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.workflow.domain.dto.WorkflowFormVersionDTO;
import com.hk.workflow.domain.dto.WorkflowFormPublishDTO;
import com.hk.workflow.domain.dto.WorkflowFormVersionQueryDTO;
import com.hk.workflow.domain.form.WorkflowFormMetadata;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;
import com.hk.workflow.service.IWorkflowFormVersionService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工作流表单设计接口。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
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
    public AjaxResult<?> fieldCapabilities() {
        return success(WorkflowFormMetadata.fieldCapabilities());
    }

    /**
     * 保存表单版本草稿。
     *
     * @param dto 草稿请求
     * @return 保存后的草稿
     */
    @PostMapping("/draft")
    public AjaxResult<?> saveDraft(@Valid @RequestBody WorkflowFormVersionDTO dto) {
        return success(formVersionService.saveDraft(dto));
    }

    /**
     * 独立发布表单草稿。
     *
     * @param dto 表单发布请求
     * @return 已发布的表单版本
     */
    @PostMapping("/publish")
    public AjaxResult<?> publish(@Valid @RequestBody WorkflowFormPublishDTO dto) {
        return success(formVersionService.publishDraft(dto));
    }

    /**
     * 分页查询表单设计版本。
     *
     * @param query 表单版本查询条件
     * @return 表单版本分页列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WorkflowFormVersionQueryDTO query) {
        startPage();
        List<WorkflowFormVersionVO> list = formVersionService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 查询指定流程定义的表单版本。
     *
     * @param definitionId 流程定义标识
     * @return 版本列表
     */
    @GetMapping("/versions")
    public AjaxResult<?> versions(@RequestParam(required = false) Long definitionId,
                                  @RequestParam(required = false) String definitionCode) {
        if (definitionCode != null && !definitionCode.isBlank()) {
            return success(formVersionService.selectVersionListByDefinitionCode(definitionCode));
        }
        return success(formVersionService.selectVersionList(definitionId));
    }

    /**
     * 查询指定流程定义下已发布的表单版本，供流程设计绑定使用。
     *
     * @param definitionCode 流程定义稳定编码
     * @return 已发布表单版本列表
     */
    @GetMapping("/published-versions")
    public AjaxResult<?> publishedVersions(@RequestParam String definitionCode) {
        return success(formVersionService.selectPublishedVersionListByDefinitionCode(definitionCode));
    }

    /**
     * 查询表单版本详情。
     *
     * @param id 版本标识
     * @return 版本详情
     */
    @GetMapping("/versions/{id}")
    public AjaxResult<?> detail(@PathVariable Long id) {
        return success(formVersionService.selectDetail(id));
    }
}
