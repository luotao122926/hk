import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyInTransitInventory,
    deleteInTransitInventory,
    getInTransitInventory,
    type InTransitInventoryRow,
    listInTransitInventories,
    saveInTransitInventory,
    showError
} from '@hk/core'

export function useInTransitInventories() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<InTransitInventoryRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyInTransitInventory())
    const formTitle = shallowRef('新增在途库存')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listInTransitInventories(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载在途库存失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增在途库存'
        formModel.value = createEmptyInTransitInventory()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑在途库存'
        formModel.value = {...createEmptyInTransitInventory(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getInTransitInventory(id)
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

    async function submitForm(payload: InTransitInventoryRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.planUnitId == null) {
                throw new Error('计划单元不能为空')
            }
            if (payload.docType == null || payload.docType === '') {
                throw new Error('单据类型不能为空')
            }
            if (payload.docNo == null || payload.docNo === '') {
                throw new Error('单据号不能为空')
            }
            if (payload.receiptQty == null || payload.receiptQty === '') {
                throw new Error('供应数量不能为空')
            }
            if (payload.expectedDate == null || payload.expectedDate === '') {
                throw new Error('预计到期日不能为空')
            }
            if (payload.receiptStatus == null || payload.receiptStatus === '') {
                throw new Error('供应状态不能为空')
            }
            if (!['OPEN', 'RECEIVED', 'CANCELLED'].includes(String(payload.receiptStatus))) {
                throw new Error('供应状态无效')
            }
            if (payload.receiptQty != null && payload.receiptQty !== '' && (!/^\d{1,20}(\.\d{1,4})?$/.test(String(payload.receiptQty)) || Number(payload.receiptQty) <= 0)) {
                throw new Error('供应数量必须为大于0的非负数，最多20位整数及4位小数')
            }
            await saveInTransitInventory(payload)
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
            await deleteInTransitInventory(id)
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





