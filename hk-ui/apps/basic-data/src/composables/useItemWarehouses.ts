import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyItemWarehouse,
    deleteItemWarehouse,
    getItemWarehouse,
    type ItemWarehouseRow,
    listItemWarehouses,
    saveItemWarehouse,
    showError
} from '@hk/core'

export function useItemWarehouses() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ItemWarehouseRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyItemWarehouse())
    const formTitle = shallowRef('新增物料仓库关系')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listItemWarehouses(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载物料仓库关系失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增物料仓库关系'
        formModel.value = createEmptyItemWarehouse()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑物料仓库关系'
        formModel.value = {...createEmptyItemWarehouse(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getItemWarehouse(id)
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

    async function submitForm(payload: ItemWarehouseRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.itemCode || payload.itemCode.length > 20) {
                throw new Error('请选择物料，物料编码不能超过20个字符')
            }
            if (!payload.warehouseId || !payload.warehouseCode || payload.warehouseCode.length > 20) {
                throw new Error('请选择仓库，仓库编码不能超过20个字符')
            }
            await saveItemWarehouse(payload)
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
            await deleteItemWarehouse(id)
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
