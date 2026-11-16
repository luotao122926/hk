import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createItemGroupSpecification,
    deleteItemGroupSpecification,
    getItemGroupSpecification,
    listItemGroupSpecifications,
    type ItemGroupSpecificationQuery,
    type ItemGroupSpecificationRow,
    updateItemGroupSpecification
} from 'core'

function createEmptyModel(): ItemGroupSpecificationRow {
    return {
        itemGroupId: undefined, itemGroupCode: '', itemGroupName: '', specification: '',
        specificationData: '', status: '0', remark: ''
    }
}

export function useItemGroupSpecifications() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ItemGroupSpecificationRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增物料组规格')
    const formModel = ref<ItemGroupSpecificationRow>(createEmptyModel())
    const query = reactive<ItemGroupSpecificationQuery>({
        pageNum: 1, pageSize: 10, itemGroupCode: '', itemGroupName: '', specification: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listItemGroupSpecifications(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取物料组规格失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增物料组规格'
        formModel.value = createEmptyModel()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑物料组规格'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getItemGroupSpecification(id)
            formModel.value = {...createEmptyModel(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取物料组规格详情失败'
        }
    }

    async function submitForm(payload: ItemGroupSpecificationRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (payload.itemGroupId === undefined) {
                throw new Error('请选择物料组')
            }
            if (!payload.specification.trim()) {
                throw new Error('请输入规格')
            }
            if (payload.id) {
                await updateItemGroupSpecification(payload)
            } else {
                await createItemGroupSpecification(payload)
            }
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料组规格失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id: string | number) {
        listError.value = ''
        try {
            await deleteItemGroupSpecification(id)
            await fetchRows()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除物料组规格失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, itemGroupCode: '', itemGroupName: '', specification: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
        fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
    }
}
