import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyRouting,
    type RoutingRow,
    deleteRouting,
    getRouting,
    listRoutings,
    saveRouting,
    showError
} from 'core'

export function useRoutings() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<RoutingRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyRouting())
    const formTitle = shallowRef('新增工艺路径')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listRoutings(query)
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
        formModel.value = createEmptyRouting()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string | number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑工艺路径'
        formModel.value = {...createEmptyRouting(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getRouting(id)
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

    async function submitForm(payload: RoutingRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.routingCode === null || payload.routingCode === undefined || !String(payload.routingCode).trim()) {
                throw new Error('工艺路径编码不能为空')
            }
            if (String(payload.routingCode || '').length > 20) {
                throw new Error('工艺路径编码长度不能超过20个字符')
            }
            if (payload.routingName === null || payload.routingName === undefined || !String(payload.routingName).trim()) {
                throw new Error('工艺路径名称不能为空')
            }
            if (String(payload.routingName || '').length > 50) {
                throw new Error('工艺路径名称长度不能超过50个字符')
            }
            await saveRouting(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存工艺路径失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string | number) {
        if (!id) {
            return
        }
        try {
            await deleteRouting(id)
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
