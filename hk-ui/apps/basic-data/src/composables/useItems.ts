import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyItem,
    createItem,
    deleteItem,
    getItem,
    type ItemQuery,
    type ItemRow,
    listItems,
    updateItem,
    validateItem
} from '@hk/core'

export function useItems() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ItemRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增物料')
    const formModel = ref<ItemRow>(createEmptyItem())
    const query = reactive<ItemQuery>({pageNum: 1, pageSize: 10})
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchItems() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listItems(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取物料主数据失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增物料'
        formModel.value = createEmptyItem()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑物料'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getItem(id)
            formModel.value = {...createEmptyItem(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取物料详情失败'
        }
    }

    async function submitForm(payload: ItemRow) {
        saving.value = true
        dialogError.value = ''
        try {
            validateItem(payload)
            payload.expiryCostRate = payload.expiryCostRate === '' ? null : payload.expiryCostRate
            payload.unitCost = payload.unitCost === '' ? null : payload.unitCost
            if (payload.id) {
                await updateItem(payload)
            } else {
                await createItem(payload)
            }
            formOpen.value = false
            await fetchItems()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料失败'
        } finally {
            saving.value = false
        }
    }

    async function removeItem(id: string | number) {
        listError.value = ''
        try {
            await deleteItem(id)
            await fetchItems()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除物料失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.keys(query).forEach(key => delete query[key])
        Object.assign(query, {pageNum: 1, pageSize: 10})
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchItems, openCreateForm, openEditForm, submitForm, removeItem, closeForm, resetFilters
    }
}
