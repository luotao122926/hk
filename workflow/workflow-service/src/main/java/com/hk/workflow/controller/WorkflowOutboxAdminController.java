package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.workflow.domain.dto.WorkflowEventOutboxDTO;
import com.hk.workflow.domain.vo.WorkflowEventOutboxVO;
import com.hk.workflow.service.IWorkflowEventOutboxService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工作流事件发件箱管理接口。
 *
 * @author hk
 * @date 2026-10-13 14:43:28
 */
@RestController
@RequestMapping("/outbox")
public class WorkflowOutboxAdminController extends BaseController {

    @Resource
    private IWorkflowEventOutboxService outboxService;

    /**
     * 分页查询工作流事件发件箱记录。
     *
     * @param query 查询条件
     * @return 发件箱记录分页列表
     */
    @PostMapping("/list")
    public TableDataInfo list(@Validated @RequestBody WorkflowEventOutboxDTO query) {
        startPage();
        List<WorkflowEventOutboxVO> rows = outboxService.selectList(query);
        return getDataTable(rows);
    }

    /**
     * 直接重新投递尚未完成的事件。
     *
     * @param id 发件箱记录标识
     * @return 操作结果
     */
    @Log(title = "工作流事件重投", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/retry")
    public AjaxResult<?> retry(@PathVariable Long id) {
        outboxService.retry(id);
        return success();
    }
}
