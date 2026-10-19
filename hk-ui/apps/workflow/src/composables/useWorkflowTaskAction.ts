import {computed, shallowRef} from 'vue'
import {
    executeWorkflowTaskAction,
    getWorkflowApplicationDetail,
    showError,
    type WorkflowApplicationDetail
} from '@hk/core'

export interface WorkflowActionTask {
    applicationId: string
    taskId: string
    title: string
}

export interface WorkflowTaskActionPayload {
    action: string
    comment: string
    targetUserIds?: string[]
}

const supportedActions = new Set(['APPROVE', 'REJECT_END', 'TRANSFER'])

export function isSupportedWorkflowTaskAction(action: string) {
    return supportedActions.has(action)
}

export function useWorkflowTaskAction(onCompleted: () => Promise<void>) {
    const actionTask = shallowRef<WorkflowActionTask>()
    const actionDetail = shallowRef<WorkflowApplicationDetail>()
    const actionId = shallowRef('')
    const submitting = shallowRef(false)
    const opening = shallowRef(false)
    const availableActions = computed(() =>
        (actionDetail.value?.availableActions || []).filter(isSupportedWorkflowTaskAction))

    function closeAction() {
        if (submitting.value) {
            return
        }
        actionTask.value = undefined
        actionDetail.value = undefined
        actionId.value = ''
    }

    async function openAction(task: WorkflowActionTask) {
        if (opening.value || submitting.value) {
            return
        }
        opening.value = true
        try {
            const response = await getWorkflowApplicationDetail(task.applicationId, task.taskId)
            actionDetail.value = response.data
            if (!Object.prototype.hasOwnProperty.call(response.data, 'actionableTaskId')) {
                closeAction()
                await showError('审批详情接口未返回可办理任务标识，请确认当前工作流服务已更新')
                return
            }
            if (response.data.actionableTaskId !== task.taskId) {
                closeAction()
                await onCompleted()
                await showError('当前任务已结束、已转交或不属于当前用户，列表已刷新')
                return
            }
            if (availableActions.value.length === 0) {
                const actions = response.data.availableActions || []
                closeAction()
                await showError(actions.length
                    ? '当前节点配置的审批动作尚未得到页面支持，请检查流程节点动作配置'
                    : '当前节点没有配置可办理的审批动作')
                return
            }
            actionId.value = crypto.randomUUID()
            actionTask.value = task
        } catch (cause) {
            closeAction()
            await showError(cause instanceof Error ? cause.message : '审批上下文加载失败')
        } finally {
            opening.value = false
        }
    }

    async function submitAction(payload: WorkflowTaskActionPayload) {
        if (submitting.value || !actionTask.value || !actionDetail.value || !actionId.value) {
            return
        }
        if (!availableActions.value.includes(payload.action)) {
            return
        }
        const targetUserIds = payload.action === 'TRANSFER' ? (payload.targetUserIds || []).map(id => id.trim()).filter(Boolean) : []
        if (payload.action === 'TRANSFER' && targetUserIds.length !== 1) {
            await showError('请选择一位转审人')
            return
        }
        submitting.value = true
        try {
            await executeWorkflowTaskAction({
                applicationId: actionTask.value.applicationId,
                taskId: actionTask.value.taskId,
                action: payload.action,
                actionId: actionId.value,
                expectedVersion: actionDetail.value.version,
                comment: payload.comment,
                targetUserIds
            })
            actionTask.value = undefined
            actionDetail.value = undefined
            actionId.value = ''
            await onCompleted()
        } catch (cause) {
            await showError(cause instanceof Error ? cause.message : '任务处理失败')
        } finally {
            submitting.value = false
        }
    }

    return {actionTask, availableActions, submitting, opening, openAction, closeAction, submitAction}
}
