package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.service.query.WorkflowApplicationDetailService;
import com.hk.workflow.domain.dto.WorkflowApplicationStartDTO;
import com.hk.workflow.domain.dto.WorkflowApplicationDTO;
import com.hk.workflow.domain.vo.WorkflowApplicationListItemVO;
import com.hk.workflow.service.IWorkflowApplicationService;
import com.hk.workflow.service.submission.WorkflowSubmissionService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @Resource
    private WorkflowSubmissionService submissionService;

    /**
     * 由工作流服务直接提交当前用户填写的申请。
     *
     * @param request 工作流页面提交数据
     * @return 提交结果
     */
    @PostMapping("/submit")
    public AjaxResult<SubmissionResult> submit(@Valid @RequestBody WorkflowApplicationStartDTO request) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUserid() == null) {
            return error("当前用户未登录");
        }
        String departmentId = loginUser.getSysUser() == null || loginUser.getSysUser().getDeptId() == null
                ? null : String.valueOf(loginUser.getSysUser().getDeptId());
        String requestId = request.requestId().trim();
        WorkflowSubmitRequest submitRequest = new WorkflowSubmitRequest(
                request.processVersionId(), "WORKFLOW:" + requestId, request.title(),
                request.formData(), request.displayData(), request.starterSelections(), requestId,
                String.valueOf(loginUser.getUserid()), loginUser.getUsername(), departmentId, null);
        return success(submissionService.submit(submitRequest, false));
    }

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
     * @param taskId 指定审批上下文的任务标识，不指定时选择当前用户可办理的首个任务
     * @return 申请聚合详情
     */
    @GetMapping("/{applicationId}/detail")
    public AjaxResult<?> detail(@PathVariable Long applicationId,
                               @RequestParam(required = false) String taskId) {
        return success(detailService.detail(
                applicationId, String.valueOf(SecurityUtils.getUserId()), SecurityUtils.isAdmin(), taskId));
    }
}
