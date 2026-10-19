import { reactive, shallowRef } from 'vue';
import { listWorkflowTasks, showError } from '@hk/core';
import { useWorkflowTaskAction } from './useWorkflowTaskAction';
export function useWorkflowTaskCenter() {
    const activeTab = shallowRef('todo');
    const taskRows = shallowRef([]);
    const loading = shallowRef(false);
    const query = reactive({ pageNum: 1, pageSize: 10 });
    const total = shallowRef(0);
    const taskAction = useWorkflowTaskAction(load);
    let loadSequence = 0;
    async function load() {
        const sequence = ++loadSequence;
        loading.value = true;
        try {
            const response = await listWorkflowTasks(activeTab.value, query);
            if (sequence !== loadSequence) {
                return;
            }
            taskRows.value = response.rows || [];
            total.value = response.total || 0;
        }
        catch (cause) {
            if (sequence !== loadSequence) {
                return;
            }
            await showError(cause instanceof Error ? cause.message : '任务中心加载失败');
        }
        finally {
            if (sequence === loadSequence) {
                loading.value = false;
            }
        }
    }
    async function changeTab(tab) {
        activeTab.value = tab;
        query.pageNum = 1;
        await load();
    }
    async function search(values) {
        Object.keys(query).forEach(key => {
            if (key !== 'pageNum' && key !== 'pageSize') {
                delete query[key];
            }
        });
        Object.assign(query, values, { pageNum: 1 });
        await load();
    }
    async function reset() {
        await search({});
    }
    return {
        activeTab,
        taskRows,
        query,
        total,
        loading,
        ...taskAction,
        load,
        changeTab,
        search,
        reset
    };
}
