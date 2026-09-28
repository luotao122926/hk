package com.hk.workflow.service.query;

import com.hk.common.core.web.page.TableDataInfo;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.port.WorkflowEngineQueryPort;
import com.hk.workflow.domain.vo.WorkflowTaskListItemVO;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 当前用户工作流待办和已办查询服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowTaskQueryService {

    private final WorkflowEngineQueryPort queryPort;
    private final IWorkflowApplicationService applicationService;

    /**
     * 创建任务中心查询服务。
     *
     * @param queryPort         引擎查询端口
     * @param applicationService 申请持久化服务
     */
    public WorkflowTaskQueryService(WorkflowEngineQueryPort queryPort,
                                    IWorkflowApplicationService applicationService) {
        this.queryPort = queryPort;
        this.applicationService = applicationService;
    }

    /**
     * @param userId 用户标识 @param pageNum 页码 @param pageSize 每页数量 @return 待办分页
     */
    public TableDataInfo todo(String userId, int pageNum, int pageSize) {
        WorkflowEngineQueryPort.WorkflowTaskPage taskPage = queryPort.findTodoTasks(userId, pageNum, pageSize);
        List<WorkflowEngineQueryPort.WorkflowTaskListSnapshot> tasks = taskPage.rows();
        Map<String, WorkflowApplication> applications = applications(
                tasks.stream().map(WorkflowEngineQueryPort.WorkflowTaskListSnapshot::processInstanceId).toList());
        List<WorkflowTaskListItemVO> rows = tasks.stream().map(task -> {
            WorkflowApplication application = applications.get(task.processInstanceId());
            return application == null ? null : new WorkflowTaskListItemVO(
                    task.taskId(), String.valueOf(application.getId()), task.nodeCode(), task.taskName(),
                    application.getBusinessType(), application.getBusinessId(), application.getTitle(),
                    application.getApplicantName(), application.getStatus(), task.assignee(), date(task.startedAt()),
                    null, application.getVersion());
        }).filter(Objects::nonNull).toList();
        return table(rows, taskPage.total());
    }

    /**
     * @param userId 用户标识 @param pageNum 页码 @param pageSize 每页数量 @return 已办分页
     */
    public TableDataInfo done(String userId, int pageNum, int pageSize) {
        WorkflowEngineQueryPort.WorkflowTaskPage taskPage = queryPort.findDoneTasks(userId, pageNum, pageSize);
        List<WorkflowEngineQueryPort.WorkflowTaskListSnapshot> tasks = taskPage.rows();
        Map<String, WorkflowApplication> applications = applications(
                tasks.stream().map(WorkflowEngineQueryPort.WorkflowTaskListSnapshot::processInstanceId).toList());
        List<WorkflowTaskListItemVO> rows = tasks.stream().map(task -> {
            WorkflowApplication application = applications.get(task.processInstanceId());
            return application == null ? null : new WorkflowTaskListItemVO(
                    task.taskId(), String.valueOf(application.getId()), task.nodeCode(), task.taskName(),
                    application.getBusinessType(), application.getBusinessId(), application.getTitle(),
                    application.getApplicantName(), application.getStatus(), task.assignee(), date(task.startedAt()),
                    date(task.completedAt()), application.getVersion());
        }).filter(Objects::nonNull).toList();
        return table(rows, taskPage.total());
    }

    private Map<String, WorkflowApplication> applications(Collection<String> processInstanceIds) {
        return applicationService.selectByProcessInstanceIds(List.copyOf(processInstanceIds));
    }

    private static TableDataInfo table(List<?> rows, long total) {
        TableDataInfo result = new TableDataInfo(rows, total);
        result.setCode(200);
        result.setMsg("查询成功");
        return result;
    }

    /**
     * 将引擎时间点转换为接口日期类型。
     *
     * @param value 时间点
     * @return 日期，原值为空时返回空
     */
    private static Date date(java.time.Instant value) {
        return value == null ? null : Date.from(value);
    }
}
