import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyStandardRouting,
    type StandardRoutingRow,
    deleteStandardRouting,
    getStandardRouting,
    listStandardRoutings,
    saveStandardRouting,
    showError
} from 'core'

export function useStandardRoutings() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<StandardRoutingRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyStandardRouting())
    const formTitle = shallowRef('新增标准工序')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listStandardRoutings(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载标准工序失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增标准工序'
        formModel.value = createEmptyStandardRouting()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑标准工序'
        formModel.value = {...createEmptyStandardRouting(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getStandardRouting(id)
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

    async function submitForm(payload: StandardRoutingRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.standardRoutingCode === null || payload.standardRoutingCode === undefined || !String(payload.standardRoutingCode).trim()) {
                throw new Error('标准工序编码不能为空')
            }
            if (String(payload.standardRoutingCode || '').length > 20) {
                throw new Error('标准工序编码长度不能超过20个字符')
            }
            if (payload.standardRoutingName === null || payload.standardRoutingName === undefined || !String(payload.standardRoutingName).trim()) {
                throw new Error('标准工序名称不能为空')
            }
            if (String(payload.standardRoutingName || '').length > 50) {
                throw new Error('标准工序名称长度不能超过50个字符')
            }
            await saveStandardRouting(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存标准工序失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteStandardRouting(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除标准工序失败')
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
