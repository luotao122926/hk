package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.workflow.domain.assignee.ApprovalAssigneeRuleRegistry;
import com.hk.workflow.domain.dto.WorkflowProcessPublishDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工作流流程设计与版本发布接口。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@RestController
@RequestMapping("/process-design")
public class WorkflowProcessDesignController extends BaseController {

    @Resource
    private IWorkflowProcessVersionService processVersionService;

    @Resource
    private ApprovalAssigneeRuleRegistry approvalRuleRegistry;

    /**
     * 保存流程版本草稿。
     *
     * @param dto 草稿请求
     * @return 保存后的草稿
     */
    @PostMapping("/draft")
    public AjaxResult<?> saveDraft(@Valid @RequestBody WorkflowProcessVersionDTO dto) {
        return success(processVersionService.saveDraft(dto));
    }

    /**
     * 查询指定流程定义的流程版本。
     *
     * @param definitionId   流程定义标识
     * @param definitionCode 流程定义稳定编码，优先于标识
     * @return 版本列表
     */
    @GetMapping("/versions")
    public AjaxResult<?> versions(@RequestParam(required = false) Long definitionId,
                                  @RequestParam(required = false) String definitionCode) {
        if (definitionCode != null && !definitionCode.isBlank()) {
            return success(processVersionService.selectVersionListByDefinitionCode(definitionCode));
        }
        return success(processVersionService.selectVersionList(definitionId));
    }

    /**
     * 分页查询流程设计版本。
     *
     * @param query 流程版本查询条件
     * @return 流程版本分页列表
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody WorkflowProcessVersionQueryDTO query) {
        startPage();
        List<WorkflowProcessVersionVO> list = processVersionService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 查询所有可发起的已发布流程版本。
     *
     * @return 已发布流程版本列表
     */
    @GetMapping("/published")
    public AjaxResult<?> published() {
        return success(processVersionService.selectPublishedList());
    }

    /**
     * 查询流程版本详情。
     *
     * @param id 版本标识
     * @return 版本详情
     */
    @GetMapping("/versions/{id}")
    public AjaxResult<?> detail(@PathVariable Long id) {
        return success(processVersionService.selectDetail(id));
    }

    /**
     * 发布流程画布版本，并将同一业务类型的旧发布版本标记为已替代。
     *
     * @param dto 流程版本发布请求
     * @return 操作结果
     */
    @PostMapping("/publish")
    public AjaxResult<?> publish(@Valid @RequestBody WorkflowProcessPublishDTO dto) {
        processVersionService.publish(dto);
        return success();
    }

    /**
     * 查询中心工作流内置审批人规则目录。
     *
     * @return 审批人规则目录
     */
    @GetMapping("/approval-rules")
    public AjaxResult<?> approvalRules() {
        return success(approvalRuleRegistry.descriptors());
    }
}
