package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.workflow.domain.dto.WorkflowBusinessTypeDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessTypeVO;
import com.hk.workflow.service.IWorkflowBusinessTypeService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工作流业务类型管理接口。
 *
 * @author hk
 * @date 2026-09-23 10:30:00
 */
@RestController
@RequestMapping("/business-type")
public class WorkflowBusinessTypeController extends BaseController {

    @Resource
    private IWorkflowBusinessTypeService workflowBusinessTypeService;

    /**
     * 分页查询工作流业务类型。
     *
     * @param query 查询条件
     * @return 业务类型分页列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WorkflowBusinessTypeDTO query) {
        startPage();
        List<WorkflowBusinessTypeVO> list = workflowBusinessTypeService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 查询工作流业务类型详情。
     *
     * @param id 记录标识
     * @return 业务类型详情
     */
    @GetMapping("/{id}")
    public AjaxResult<Object> detail(@PathVariable Long id) {
        return success(workflowBusinessTypeService.selectDetail(id));
    }

    /**
     * 新增工作流业务类型。
     *
     * @param dto 业务类型请求
     * @return 操作结果
     */
    @Log(title = "工作流业务类型", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult<Object> add(@Validated @RequestBody WorkflowBusinessTypeDTO dto) {
        return toAjax(workflowBusinessTypeService.createBusinessType(dto));
    }

    /**
     * 修改工作流业务类型允许编辑的基础信息。
     *
     * @param dto 业务类型请求
     * @return 操作结果
     */
    @Log(title = "工作流业务类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult<Object> edit(@Validated @RequestBody WorkflowBusinessTypeDTO dto) {
        return toAjax(workflowBusinessTypeService.updateBusinessType(dto));
    }

    /**
     * 启用或停用工作流业务类型。
     *
     * @param id      记录标识
     * @param status  状态
     * @param version 期望版本
     * @return 操作结果
     */
    @Log(title = "工作流业务类型状态", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/status")
    public AjaxResult<Object> status(@PathVariable Long id,
                                     @RequestParam String status,
                                     @RequestParam Integer version) {
        return toAjax(workflowBusinessTypeService.updateStatus(id, status, version));
    }
}
