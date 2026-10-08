import {computed, ref} from 'vue'
import {
  executeWorkflowTaskAction,
  getWorkflowApplicationDetail,
  listWorkflowTasks,
  showError,
  type WorkflowApplicationDetail,
  type WorkflowTaskListItem
} from '@hk/core'

export type WorkflowTaskCenterTab = 'todo' | 'done'

const supportedActions = new Set(['APPROVE', 'REJECT_END'])

export function useWorkflowTaskCenter() {
  const activeTab = ref<WorkflowTaskCenterTab>('todo')
  const taskRows = ref<WorkflowTaskListItem[]>([])
  const loading = ref(false)
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const submitting = ref(false)
  const actionTask = ref<WorkflowTaskListItem>()
  const actionDetail = ref<WorkflowApplicationDetail>()
  const actionId = ref('')

  const availableActions = computed(() =>
    (actionDetail.value?.availableActions || []).filter(action => supportedActions.has(action))
  )

  async function load() {
    loading.value = true
    try {
      const response = await listWorkflowTasks(activeTab.value, {pageNum: pageNum.value, pageSize: pageSize.value})
      taskRows.value = response.rows || []
      total.value = response.total || 0
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '任务中心加载失败')
    } finally {
      loading.value = false
    }
  }

  async function changeTab(tab: WorkflowTaskCenterTab) {
    activeTab.value = tab
    pageNum.value = 1
    await load()
  }

  async function openAction(row: WorkflowTaskListItem) {
    try {
      const response = await getWorkflowApplicationDetail(row.applicationId)
      actionTask.value = row
      actionDetail.value = response.data
      actionId.value = crypto.randomUUID()
      if (availableActions.value.length === 0) {
        closeAction()
        await showError('当前节点没有可由此页面完整办理的动作')
      }
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '审批上下文加载失败')
    }
  }

  function closeAction() {
    if (submitting.value) return
    actionTask.value = undefined
    actionDetail.value = undefined
    actionId.value = ''
  }

  async function submitAction(payload: {action: string; comment: string}) {
    if (!actionTask.value || !actionDetail.value || !actionId.value) return
    submitting.value = true
    try {
      await executeWorkflowTaskAction({
        applicationId: actionTask.value.applicationId,
        taskId: actionTask.value.taskId,
        action: payload.action,
        actionId: actionId.value,
        expectedVersion: actionDetail.value.version,
        comment: payload.comment,
        targetUserIds: []
      })
      actionTask.value = undefined
      actionDetail.value = undefined
      actionId.value = ''
      await load()
    } catch (cause) {
      await showError(cause instanceof Error ? cause.message : '任务处理失败')
    } finally {
      submitting.value = false
    }
  }

  return {
    activeTab,
    taskRows,
    pageNum,
    pageSize,
    total,
    loading,
    submitting,
    actionTask,
    availableActions,
    load,
    changeTab,
    openAction,
    closeAction,
    submitAction
  }
}
