import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyRoutingResourcePool,
    type RoutingResourcePoolRow,
    deleteRoutingResourcePool,
    getRoutingResourcePool,
    listRoutingResourcePools,
    saveRoutingResourcePool,
    showError
} from 'core'

export function useRoutingResourcePools() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<RoutingResourcePoolRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyRoutingResourcePool())
    const formTitle = shallowRef('新增工序资源池')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listRoutingResourcePools(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载工序资源池失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增工序资源池'
        formModel.value = createEmptyRoutingResourcePool()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑工序资源池'
        formModel.value = {...createEmptyRoutingResourcePool(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getRoutingResourcePool(id)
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

    async function submitForm(payload: RoutingResourcePoolRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.routingId) throw new Error('请选择工序')
            if (!payload.poolCode?.trim() || payload.poolCode.length > 20) throw new Error('请选择资源池，编码最多20个字符')
            if (!payload.priorityFlag) throw new Error('请选择主备优先级')
            await saveRoutingResourcePool(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存工序资源池失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteRoutingResourcePool(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除工序资源池失败')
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
