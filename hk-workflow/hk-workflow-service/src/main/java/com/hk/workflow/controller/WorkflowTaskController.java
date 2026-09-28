package com.hk.workflow.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import com.hk.workflow.service.approval.WorkflowApprovalService;
import com.hk.workflow.service.query.WorkflowTaskQueryService;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.domain.dto.WorkflowTaskActionDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作流任务动作接口。
 *
 * @author hk
 * @date 2026-09-22 15:10:00
 */
@RestController
@RequestMapping("/task")
public class WorkflowTaskController extends BaseController {

    private final WorkflowApprovalService approvalService;
    private final WorkflowTaskQueryService taskQueryService;

    /**
     * 创建工作流任务控制器。
     *
     * @param approvalService 审批应用服务
     * @param taskQueryService 任务查询服务
     */
    public WorkflowTaskController(WorkflowApprovalService approvalService,
                                  WorkflowTaskQueryService taskQueryService) {
        this.approvalService = approvalService;
        this.taskQueryService = taskQueryService;
    }

    /**
     * 分页查询当前用户待办任务。
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 当前用户待办任务
     */
    @GetMapping("/todo")
    public TableDataInfo todo(@RequestParam(defaultValue = "1") int pageNum,
                              @RequestParam(defaultValue = "20") int pageSize) {
        return taskQueryService.todo(String.valueOf(SecurityUtils.getUserId()), pageNum, pageSize);
    }

    /**
     * 分页查询当前用户已办任务。
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 当前用户已办任务
     */
    @GetMapping("/done")
    public TableDataInfo done(@RequestParam(defaultValue = "1") int pageNum,
                              @RequestParam(defaultValue = "20") int pageSize) {
        return taskQueryService.done(String.valueOf(SecurityUtils.getUserId()), pageNum, pageSize);
    }

    /**
     * 执行统一任务动作。
     *
     * @param dto 任务动作请求
     * @return 动作最终结果
     */
    @PostMapping("/action")
    public AjaxResult<Object> action(@Valid @RequestBody WorkflowTaskActionDTO dto) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUserid() == null) {
            return error("当前用户未登录");
        }
        String deptId = loginUser.getSysUser() == null || loginUser.getSysUser().getDeptId() == null
                ? null : String.valueOf(loginUser.getSysUser().getDeptId());
        WorkflowOperator operator = new WorkflowOperator(
                String.valueOf(loginUser.getUserid()), loginUser.getUsername(), deptId, null);
        WorkflowTaskActionCommand command = new WorkflowTaskActionCommand(
                dto.applicationId(), dto.taskId(), dto.action(), dto.actionId(), dto.expectedVersion(),
                dto.comment(), dto.targetNodeCode(), dto.targetUserIds(), dto.reason());
        return success(approvalService.execute(command, operator));
    }
}
