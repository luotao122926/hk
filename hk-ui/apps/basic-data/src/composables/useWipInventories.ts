import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyWipInventory,
    deleteWipInventory,
    getWipInventory,
    listWipInventories,
    saveWipInventory,
    showError,
    type WipInventoryRow
} from '@hk/core'

export function useWipInventories() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<WipInventoryRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyWipInventory())
    const formTitle = shallowRef('新增在制库存')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listWipInventories(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载在制库存失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增在制库存'
        formModel.value = createEmptyWipInventory()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑在制库存'
        formModel.value = {...createEmptyWipInventory(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getWipInventory(id)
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

    async function submitForm(payload: WipInventoryRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.planUnitId == null) {
                throw new Error('计划单元不能为空')
            }
            if (payload.wipQty == null || payload.wipQty === '') {
                throw new Error('在制数量不能为空')
            }
            if (payload.expectedCompletionDate == null || payload.expectedCompletionDate === '') {
                throw new Error('预计完工日期不能为空')
            }
            if (payload.wipStatus == null || payload.wipStatus === '') {
                throw new Error('在制状态不能为空')
            }
            if (payload.wipQty != null && payload.wipQty !== '' && (!/^\d{1,20}(\.\d{1,4})?$/.test(String(payload.wipQty)) || Number(payload.wipQty) <= 0)) {
                throw new Error('在制数量必须为大于0的非负数，最多20位整数及4位小数')
            }
            await saveWipInventory(payload)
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
            await deleteWipInventory(id)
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





