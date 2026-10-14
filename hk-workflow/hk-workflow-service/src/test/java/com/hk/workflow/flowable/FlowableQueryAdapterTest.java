package com.hk.workflow.flowable;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricActivityInstanceQuery;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 流程实际经过节点的引擎查询测试。
 *
 * @author hk
 * @date 2026-10-13 18:00:00
 */
class FlowableQueryAdapterTest {

    /**
     * 验证网关及重复会签节点保留各次活动结束状态，空历史返回空集合。
     */
    @Test
    void shouldReadAllActivityOccurrencesForExactInstance() {
        HistoryService history = mock(HistoryService.class);
        HistoricActivityInstanceQuery query = mock(HistoricActivityInstanceQuery.class);
        HistoricActivityInstance gateway = mock(HistoricActivityInstance.class);
        HistoricActivityInstance completed = mock(HistoricActivityInstance.class);
        HistoricActivityInstance active = mock(HistoricActivityInstance.class);
        when(history.createHistoricActivityInstanceQuery()).thenReturn(query);
        when(query.processInstanceId("instance")).thenReturn(query);
        when(gateway.getActivityId()).thenReturn("split");
        when(gateway.getEndTime()).thenReturn(new Date());
        when(completed.getActivityId()).thenReturn("approval");
        when(completed.getEndTime()).thenReturn(new Date());
        when(active.getActivityId()).thenReturn("approval");
        when(query.list()).thenReturn(List.of(gateway, completed, active));
        FlowableQueryAdapter adapter = new FlowableQueryAdapter(mock(TaskService.class), mock(RuntimeService.class), history);

        assertEquals(List.of(new FlowableQueryAdapter.WorkflowActivitySnapshot("split", true),
                        new FlowableQueryAdapter.WorkflowActivitySnapshot("approval", true),
                        new FlowableQueryAdapter.WorkflowActivitySnapshot("approval", false)),
                adapter.findActivityHistory("instance"));
        when(query.list()).thenReturn(List.of());
        assertEquals(List.of(), adapter.findActivityHistory("instance"));
    }
}
