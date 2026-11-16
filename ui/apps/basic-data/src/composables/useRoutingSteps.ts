import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyRoutingStep,
    type RoutingStepRow,
    deleteRoutingStep,
    getRoutingStep,
    listRoutingSteps,
    saveRoutingStep,
    showError
} from 'core'

export function useRoutingSteps() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<RoutingStepRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyRoutingStep())
    const formTitle = shallowRef('新增工艺路径')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listRoutingSteps(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载工艺路径失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增工艺路径'
        formModel.value = createEmptyRoutingStep()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑工艺路径'
        formModel.value = {...createEmptyRoutingStep(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getRoutingStep(id)
            if (!response.data) {
                throw new Error('数据不存在或无权查看')
            }
            formModel.value = response.data
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '加载详情失败'
        } finally {
            detailLoading.value = false
        }
    }

    async function submitForm(payload: RoutingStepRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.routingStepCode?.trim() || payload.routingStepCode.length > 20) {
                throw new Error('工艺路径编号必填且最多20个字符')
            }
            if (!Number.isInteger(payload.seqNo) || Number(payload.seqNo) < 1 || Number(payload.seqNo) > 9999) {
                throw new Error('顺序号必须为1至9999的整数')
            }
            if (!payload.routingId) throw new Error('请选择工序')
            await saveRoutingStep(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存工艺路径失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteRoutingStep(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除工艺路径失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => delete query[key])
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {
        loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
        fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
    }
}
