import {computed, onMounted, shallowRef} from 'vue'
import {listPublishedWorkflowProcessVersions, showError, showNotice, type WorkflowProcessVersion} from '@hk/core'
import {buildWorkflowStartDefinitions, type WorkflowStartDefinition} from '../utils/workflow-start-catalog'
import {useWorkflowBusinessTypeOptions} from './useWorkflowBusinessTypeOptions'

/**
 * 加载当前可发起的流程目录，并提示由业务系统完成申请提交。
 */
export function useWorkflowStart() {
    const rows = shallowRef<WorkflowProcessVersion[]>([])
    const definitions = computed(() => buildWorkflowStartDefinitions(rows.value))
    const loading = shallowRef(false)
    const businessTypes = useWorkflowBusinessTypeOptions()

    async function loadRows(): Promise<void> {
        loading.value = true
        try {
            const response = await listPublishedWorkflowProcessVersions()
            rows.value = response.data || []
        } catch (cause) {
            await showError(cause instanceof Error ? cause.message : '流程加载失败')
        } finally {
            loading.value = false
        }
    }

    async function openDefinition(_definition: WorkflowStartDefinition): Promise<void> {
        await showNotice('该流程由对应业务系统发起，请前往业务页面提交申请。', {title: '业务系统发起'})
    }

    onMounted(() => void Promise.all([loadRows(), businessTypes.load()]))
    return {definitions, businessTypes: businessTypes.options, loading, openDefinition}
}
