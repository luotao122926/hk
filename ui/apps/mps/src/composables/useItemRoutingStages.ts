import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyItemRoutingStage,
    type ItemRoutingStageRow,
    deleteItemRoutingStage,
    getItemRoutingStage,
    listItemRoutingStages,
    saveItemRoutingStage,
    showError
} from 'core'

export function useItemRoutingStages() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ItemRoutingStageRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyItemRoutingStage())
    const formTitle = shallowRef('新增物料工艺路线')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listItemRoutingStages(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载物料工艺路线失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增物料工艺路线'
        formModel.value = createEmptyItemRoutingStage()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string | number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑物料工艺路线'
        formModel.value = {...createEmptyItemRoutingStage(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getItemRoutingStage(id)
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

    async function submitForm(payload: ItemRoutingStageRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.itemCode?.trim()) throw new Error('请选择物料')
            if (!payload.processSegmentCode?.trim()) throw new Error('请选择工艺段')
            if (!payload.routingVersion?.trim()) throw new Error('工艺路线版本不能为空')
            if (payload.routingVersion.length > 20) throw new Error('工艺路线版本不能超过20个字符')
            if (!/^\d{1,6}(?:\.\d{1,6})?$/.test(String(payload.cycleDays ?? ''))) throw new Error('周期必须为非负天数，最多6位整数和6位小数')
            await saveItemRoutingStage(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料工艺路线失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string | number) {
        if (!id) {
            return
        }
        try {
            await deleteItemRoutingStage(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除物料工艺路线失败')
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
