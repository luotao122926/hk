import {computed, reactive, ref, shallowRef} from 'vue'
import {createEmptyOrderExecution, listOrderExecutions, getOrderExecution, saveOrderExecution,
    deleteOrderExecution, showError, type OrderExecutionRow} from 'core'

export function useOrderExecutions() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const formReady = shallowRef(true)
    const dialogError = shallowRef('')
    const rows = ref<OrderExecutionRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增订单行执行')
    const formModel = ref(createEmptyOrderExecution())
    const hasRows = computed(() => rows.value.length > 0)
    let listVersion = 0
    let detailVersion = 0

    async function fetchRows() {
        const version = ++listVersion
        loading.value = true
        try {
            const response = await listOrderExecutions(query)
            if (version !== listVersion) return
            rows.value = response.rows || []
            total.value = response.total || 0
            if (!rows.value.length && total.value > 0 && query.pageNum > 1) {
                query.pageNum = Math.max(1, Math.ceil(total.value / query.pageSize))
                await fetchRows()
            }
        } catch (error) {
            if (version === listVersion) void showError(error instanceof Error ? error.message : '加载执行记录失败')
        } finally {
            if (version === listVersion) loading.value = false
        }
    }

    function openCreate() {
        ++detailVersion
        detailLoading.value = false
        formReady.value = true
        formModel.value = createEmptyOrderExecution()
        formTitle.value = '新增订单行执行'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string) {
        if (!id) return
        const version = ++detailVersion
        formTitle.value = '编辑订单行执行'
        formModel.value = {...createEmptyOrderExecution(), id}
        dialogError.value = ''
        formReady.value = false
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getOrderExecution(id)
            if (version !== detailVersion) return
            if (!response.data) throw new Error('记录不存在或无权查看')
            formModel.value = response.data
            formReady.value = true
        } catch (error) {
            if (version === detailVersion) dialogError.value = error instanceof Error ? error.message : '加载详情失败'
        } finally {
            if (version === detailVersion) detailLoading.value = false
        }
    }

    async function submitForm(payload: OrderExecutionRow) {
        if (saving.value || !formReady.value) return
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.orderLineId) throw new Error('请选择客户订单行')
            if (!/^\d{1,20}$/.test(String(payload.actualCompletedQty))) throw new Error('实际完成数量必须为最多20位的非负整数')
            if (!payload.expectedFinishDate) throw new Error('请选择预计完工日期')
            if (!payload.status || !payload.dataSource) throw new Error('请选择执行状态和数据来源')
            if (payload.actualStartDate && payload.actualFinishDate && payload.actualFinishDate < payload.actualStartDate)
                throw new Error('实际完工日期不能早于实际开工日期')
            await saveOrderExecution(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存执行记录失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string) {
        if (!id) return
        try {
            await deleteOrderExecution(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除执行记录失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => delete query[key])
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {loading, saving, detailLoading, formReady, dialogError, rows, total, query, formOpen, formTitle,
        formModel, hasRows, fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery}
}
