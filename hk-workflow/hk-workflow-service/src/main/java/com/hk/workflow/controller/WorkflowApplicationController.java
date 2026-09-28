package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.workflow.service.query.WorkflowApplicationDetailService;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
import com.hk.workflow.domain.vo.WorkflowApplicationListItemVO;
import com.hk.workflow.service.IWorkflowApplicationService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工作流申请查询接口。
 *
 * @author hk
 * @date 2026-09-28 11:32:12
 */
@RestController
@RequestMapping("/application")
public class WorkflowApplicationController extends BaseController {

    @Resource
    private WorkflowApplicationDetailService detailService;

    @Resource
    private IWorkflowApplicationService applicationService;

    /**
     * 查询当前用户发起的工作流申请。
     *
     * @param query 申请查询条件
     * @return 当前用户申请分页
     */
    @GetMapping("/my/list")
    public TableDataInfo myApplications(WorkflowApplicationDTO query) {
        query.setApplicantId(String.valueOf(SecurityUtils.getUserId()));
        startPage();
        List<WorkflowApplicationListItemVO> rows = applicationService.selectMyApplicationList(query);
        return getDataTable(rows);
    }

    /**
     * 查询包含冻结表单和审批时间线的申请详情。
     *
     * @param applicationId 申请标识
     * @return 申请聚合详情
     */
    @GetMapping("/{applicationId}/detail")
    public AjaxResult<Object> detail(@PathVariable Long applicationId) {
        return success(detailService.detail(
                applicationId, String.valueOf(SecurityUtils.getUserId()), SecurityUtils.isAdmin()));
    }
}
