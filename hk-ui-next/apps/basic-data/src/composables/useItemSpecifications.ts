import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createItemSpecification,
    deleteItemSpecification,
    getItemSpecification,
    type ItemSpecificationQuery,
    type ItemSpecificationRow,
    listItemSpecifications,
    updateItemSpecification
} from '@hk/core'

function createEmptyModel(): ItemSpecificationRow {
    return {
        itemId: undefined, itemCode: '', itemName: '', specification: '', specificationData: '', status: '0', remark: ''
    }
}

export function useItemSpecifications() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ItemSpecificationRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增物料规格')
    const formModel = ref<ItemSpecificationRow>(createEmptyModel())
    const query = reactive<ItemSpecificationQuery>({
        pageNum: 1, pageSize: 10, itemCode: '', itemName: '', specification: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listItemSpecifications(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取物料规格失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增物料规格'
        formModel.value = createEmptyModel()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑物料规格'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getItemSpecification(id)
            formModel.value = {...createEmptyModel(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取物料规格详情失败'
        }
    }

    async function submitForm(payload: ItemSpecificationRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (payload.itemId === undefined) {
              throw new Error('请选择物料')
            }
            if (!payload.specification.trim()) {
              throw new Error('请输入规格')
            }
            if (payload.id) {
              await updateItemSpecification(payload)
            }
            else {
              await createItemSpecification(payload)
            }
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料规格失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id: string | number) {
        listError.value = ''
        try {
            await deleteItemSpecification(id)
            await fetchRows()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除物料规格失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {pageNum: 1, pageSize: 10, itemCode: '', itemName: '', specification: '', status: ''})
    }

    return {
        loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
        fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
    }
}
