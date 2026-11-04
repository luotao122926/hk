import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptySalesOrder,
    deleteSalesOrder,
    getSalesOrder,
    listSalesOrders,
    type SalesOrderRow,
    saveSalesOrder,
    showError
} from '@hk/core'

export function useSalesOrders() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<SalesOrderRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptySalesOrder())
    const formTitle = shallowRef('新增客户订单行')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listSalesOrders(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载客户订单行失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增客户订单行'
        formModel.value = createEmptySalesOrder()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑客户订单行'
        formModel.value = {...createEmptySalesOrder(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getSalesOrder(id)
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

    async function submitForm(payload: SalesOrderRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (String(payload.orderCode || '').length > 20) {
                throw new Error('订单编码长度不能超过20个字符')
            }
            if (!String(payload.orderLineNo || '').trim()) {
                throw new Error('订单行号不能为空')
            }
            if (String(payload.orderLineNo).length > 20) {
                throw new Error('订单行号长度不能超过20个字符')
            }
            if (payload.customerCode === null || payload.customerCode === undefined || !String(payload.customerCode).trim()) {
                throw new Error('客户编码不能为空')
            }
            if (String(payload.customerCode || '').length > 20) {
                throw new Error('客户编码长度不能超过20个字符')
            }
            if (payload.planUnitId === null || payload.planUnitId === undefined || !String(payload.planUnitId).trim()) {
                throw new Error('计划单元不能为空')
            }
            if (payload.orderQty === null || payload.orderQty === undefined) {
                throw new Error('订单数量不能为空')
            }
            if (payload.orderQty !== null && payload.orderQty !== undefined && (!Number.isFinite(Number(payload.orderQty)) || Number(payload.orderQty) <= 0 || !/^\d{1,16}(?:\.\d{1,4})?$/.test(String(payload.orderQty)))) {
                throw new Error('订单数量必须大于0，且最多保留4位小数')
            }
            if (!payload.deliveryDate) {
                throw new Error('交付日期不能为空')
            }
            if (payload.priority !== null && payload.priority !== undefined && (!Number.isInteger(Number(payload.priority)) || Number(payload.priority) < 0 || Number(payload.priority) > 99)) {
                throw new Error('优先级必须为0至99的整数')
            }
            if (payload.earlyToleranceDays !== null && payload.earlyToleranceDays !== undefined && (!Number.isInteger(Number(payload.earlyToleranceDays)) || Number(payload.earlyToleranceDays) < 0 || Number(payload.earlyToleranceDays) > 999)) {
                throw new Error('提前交付时长必须为0至999的整数')
            }
            if (payload.lateToleranceDays !== null && payload.lateToleranceDays !== undefined && (!Number.isInteger(Number(payload.lateToleranceDays)) || Number(payload.lateToleranceDays) < 0 || Number(payload.lateToleranceDays) > 999)) {
                throw new Error('延迟交付时长必须为0至999的整数')
            }
            if (payload.delayCostRate !== null && payload.delayCostRate !== undefined && (!Number.isFinite(Number(payload.delayCostRate)) || Number(payload.delayCostRate) < 0 || !/^\d{1,5}(?:\.\d{1,4})?$/.test(String(payload.delayCostRate)))) {
                throw new Error('延迟成本率必须不小于0，且最多保留4位小数')
            }
            if (String(payload.customerOrderNo || '').length > 30) {
                throw new Error('客户订单号长度不能超过30个字符')
            }
            await saveSalesOrder(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存客户订单行失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteSalesOrder(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除客户订单行失败')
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
