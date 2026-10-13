package com.hk.workflow.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.hk.workflow.domain.dto.WorkflowTaskQueryDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 任务中心成功操作人范围和动态查询映射回归测试。
 *
 * @author hk
 * @date 2026-10-09 12:00:00
 */
class WorkflowTaskListMapperTest {

    /**
     * 验证已办不依赖历史任务办理人，并应用动态筛选与去重条件。
     *
     * @throws Exception 映射资源读取或解析失败时抛出
     */
    @Test
    void shouldFindCommittedOperationsWithoutHistoryAssignee() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        String resource = "mapper/workflow/WorkflowApplicationMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        WorkflowTaskQueryDTO query = new WorkflowTaskQueryDTO();
        query.setUserId("100");
        query.setTitle("采购");
        query.setBusinessType("PURCHASE");
        query.setTaskName("审批");
        query.setCompletedAtEnd(new Date());
        var statement = configuration.getMappedStatement(
                WorkflowApplicationMapper.class.getName() + ".selectDoneTaskList");
        var boundSql = statement.getBoundSql(query);
        String sql = boundSql.getSql();
        assertTrue(sql.contains("log.operator_id = ?"));
        assertTrue(sql.contains("log.result_json is not null"));
        assertTrue(sql.contains("not exists"));
        assertTrue(sql.contains("left join ACT_HI_TASKINST"));
        assertFalse(sql.contains("history.ASSIGNEE_"));
        assertTrue(sql.contains("task_scope.title like"));
        assertTrue(sql.contains("task_scope.business_type ="));
        assertTrue(sql.contains("task_scope.task_name like"));
        assertTrue(sql.contains("interval 1 day"));
        assertEquals(14, statement.getResultMaps().get(0).getConstructorResultMappings().size());
        String todoSql = configuration.getMappedStatement(
                WorkflowApplicationMapper.class.getName() + ".selectTodoTaskList").getBoundSql(query).getSql();
        assertTrue(todoSql.contains("task.ASSIGNEE_ = ?"));
        assertTrue(todoSql.contains("candidate.USER_ID_ = ?"));
        assertTrue(todoSql.contains("task_scope.title like"));
    }
}
