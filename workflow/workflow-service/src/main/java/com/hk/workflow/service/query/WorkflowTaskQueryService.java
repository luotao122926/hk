package com.hk.workflow.service.query;

import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import com.hk.workflow.domain.dto.WorkflowTaskQueryDTO;
import com.hk.workflow.domain.enums.WorkflowOrganizationQueryType;
import com.hk.workflow.domain.vo.WorkflowTaskListItemVO;
import com.hk.workflow.mapper.WorkflowApplicationMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 当前用户工作流待办和已办查询服务。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowTaskQueryService {

    private final WorkflowApplicationMapper applicationMapper;
    private final OrganizationDirectoryPort organizationDirectory;

    /**
     * 创建任务中心查询服务。
     *
     * @param applicationMapper     申请及任务列表数据访问层
     * @param organizationDirectory 系统用户目录
     */
    public WorkflowTaskQueryService(WorkflowApplicationMapper applicationMapper,
                                    OrganizationDirectoryPort organizationDirectory) {
        this.applicationMapper = applicationMapper;
        this.organizationDirectory = organizationDirectory;
    }

    /**
     * 查询当前用户的活动任务，由公共分页上下文进行数据库分页。
     *
     * @param userId 服务端确定的当前用户标识
     * @param query  任务筛选条件
     * @return 待办任务列表
     */
    public List<WorkflowTaskListItemVO> todo(String userId, WorkflowTaskQueryDTO query) {
        query.setUserId(userId);
        return resolveAssigneeNames(applicationMapper.selectTodoTaskList(query));
    }

    /**
     * 查询当前用户成功办理的任务，不依赖引擎历史任务的办理人字段。
     *
     * @param userId 服务端确定的当前用户标识
     * @param query  任务筛选条件
     * @return 已办任务列表
     */
    public List<WorkflowTaskListItemVO> done(String userId, WorkflowTaskQueryDTO query) {
        query.setUserId(userId);
        return resolveAssigneeNames(applicationMapper.selectDoneTaskList(query));
    }

    /**
     * 按当前页办理人标识批量补充用户名，保留原分页列表及总数。
     *
     * @param rows 数据库分页后的任务列表
     * @return 已补充办理人用户名的原分页列表
     */
    private List<WorkflowTaskListItemVO> resolveAssigneeNames(List<WorkflowTaskListItemVO> rows) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        List<String> userIds = rows.stream().map(WorkflowTaskListItemVO::assignee)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        if (userIds.isEmpty()) {
            return rows;
        }
        Map<String, String> names = new LinkedHashMap<>();
        for (OrganizationDirectoryPort.OrganizationUser user : organizationDirectory.resolve(
                new OrganizationDirectoryPort.OrganizationQuery(
                        WorkflowOrganizationQueryType.USERS.name(), userIds, List.of(), List.of(), null, null, null, null))) {
            if (user.userName() != null && !user.userName().isBlank()) {
                names.put(user.userId(), user.userName());
            }
        }
        for (int index = 0; index < rows.size(); index++) {
            WorkflowTaskListItemVO row = rows.get(index);
            rows.set(index, new WorkflowTaskListItemVO(row.taskId(), row.applicationId(), row.nodeCode(),
                    row.taskName(), row.businessType(), row.businessId(), row.title(), row.applicantName(),
                    row.status(), row.assignee(), names.get(row.assignee()), row.startedAt(), row.completedAt(),
                    row.applicationVersion()));
        }
        return rows;
    }
}
