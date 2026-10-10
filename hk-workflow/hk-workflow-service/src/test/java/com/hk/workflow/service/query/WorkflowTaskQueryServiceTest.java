package com.hk.workflow.service.query;

import com.hk.workflow.domain.dto.WorkflowTaskQueryDTO;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import com.hk.workflow.domain.vo.WorkflowTaskListItemVO;
import com.hk.workflow.mapper.WorkflowApplicationMapper;
import com.github.pagehelper.Page;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * 任务查询的当前用户范围回归测试。
 *
 * @author hk
 * @date 2026-10-09 12:00:00
 */
class WorkflowTaskQueryServiceTest {

    /**
     * 验证客户端伪造用户标识不能改变待办和已办的查询范围。
     */
    @Test
    void shouldOverrideClientUserScopeForBothTabs() {
        WorkflowApplicationMapper mapper = mock(WorkflowApplicationMapper.class);
        WorkflowTaskQueryService service = new WorkflowTaskQueryService(mapper, mock(OrganizationDirectoryPort.class));
        WorkflowTaskQueryDTO query = new WorkflowTaskQueryDTO();
        query.setUserId("1");
        query.setTitle("采购");
        service.todo("100", query);
        assertEquals("100", query.getUserId());
        assertEquals("采购", query.getTitle());
        verify(mapper).selectTodoTaskList(query);
        query.setUserId("1");
        service.done("100", query);
        assertEquals("100", query.getUserId());
        verify(mapper).selectDoneTaskList(query);
    }

    /**
     * 验证待办和已办批量补充用户名，并保留用户标识及数据库分页总数。
     */
    @Test
    void shouldResolveNamesWithoutLosingPagination() {
        WorkflowApplicationMapper mapper = mock(WorkflowApplicationMapper.class);
        OrganizationDirectoryPort directory = mock(OrganizationDirectoryPort.class);
        WorkflowTaskQueryService service = new WorkflowTaskQueryService(mapper, directory);
        WorkflowTaskQueryDTO query = new WorkflowTaskQueryDTO();
        OrganizationDirectoryPort.OrganizationQuery users = new OrganizationDirectoryPort.OrganizationQuery(
                "USERS", List.of("100"), List.of(), List.of(), null, null, null, null);
        when(directory.resolve(users)).thenReturn(List.of(
                new OrganizationDirectoryPort.OrganizationUser("100", "luogu", "昵称", null)));
        Page<WorkflowTaskListItemVO> todo = new Page<>(1, 10);
        todo.setTotal(25);
        todo.add(new WorkflowTaskListItemVO("task-1", "20", "approval", "审批", "PURCHASE", "1",
                "采购申请", "admin", "APPROVING", "100", null, null, null, 1));
        todo.add(new WorkflowTaskListItemVO("task-2", "20", "approval", "审批", "PURCHASE", "1",
                "采购申请", "admin", "APPROVING", "100", null, null, null, 1));
        when(mapper.selectTodoTaskList(query)).thenReturn(todo);
        assertSame(todo, service.todo("100", query));
        assertEquals(25, todo.getTotal());
        assertEquals("100", todo.get(0).assignee());
        assertEquals("luogu", todo.get(0).assigneeName());
        assertEquals("luogu", todo.get(1).assigneeName());
        verify(directory).resolve(users);
        Page<WorkflowTaskListItemVO> done = new Page<>(1, 10);
        done.add(todo.get(0));
        when(mapper.selectDoneTaskList(query)).thenReturn(done);
        assertSame(done, service.done("100", query));
        assertEquals("luogu", done.get(0).assigneeName());
    }
}
