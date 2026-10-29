import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyInventoryBalance,
    deleteInventoryBalance,
    getInventoryBalance,
    type InventoryBalanceRow,
    listInventoryBalances,
    saveInventoryBalance,
    showError
} from '@hk/core'

export function useInventoryBalances() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<InventoryBalanceRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyInventoryBalance())
    const formTitle = shallowRef('新增库存余额')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listInventoryBalances(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载库存余额失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增库存余额'
        formModel.value = createEmptyInventoryBalance()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑库存余额'
        formModel.value = {...createEmptyInventoryBalance(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getInventoryBalance(id)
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

    async function submitForm(payload: InventoryBalanceRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.planUnitId == null) {
                throw new Error('计划单元不能为空')
            }
            if (payload.onHandQty == null || payload.onHandQty === '') {
                throw new Error('库存数量不能为空')
            }
            if (payload.allocatedQty == null || payload.allocatedQty === '') {
                throw new Error('已分配量不能为空')
            }
            if (payload.inventoryType == null || payload.inventoryType === '') {
                throw new Error('库存类型不能为空')
            }
            if (!payload.warehouseId) {
                throw new Error('请选择仓库')
            }
            if (Number(payload.allocatedQty) > Number(payload.onHandQty)) {
                throw new Error('已分配量不能超过库存数量')
            }
            if (payload.lotNo && !payload.shelfLifeUntil) {
                throw new Error('填写批次号时必须填写保质期至')
            }
            if (payload.onHandQty != null && payload.onHandQty !== '' && (!/^\d{1,20}(\.\d{1,4})?$/.test(String(payload.onHandQty)))) {
                throw new Error('库存数量必须为非负数，最多20位整数及4位小数')
            }
            if (payload.allocatedQty != null && payload.allocatedQty !== '' && (!/^\d{1,20}(\.\d{1,4})?$/.test(String(payload.allocatedQty)))) {
                throw new Error('已分配量必须为非负数，最多20位整数及4位小数')
            }
            if (payload.inventoryUpperLimit != null && payload.inventoryUpperLimit !== '' && (!/^\d{1,20}(\.\d{1,4})?$/.test(String(payload.inventoryUpperLimit)))) {
                throw new Error('库存上限必须为非负数，最多20位整数及4位小数')
            }
            await saveInventoryBalance(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存关系失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteInventoryBalance(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除关系失败')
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





