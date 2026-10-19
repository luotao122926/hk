import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createItemSubstitute,
    deleteItemSubstitute,
    getItemSubstitute,
    type ItemSubstituteQuery,
    type ItemSubstituteRow,
    listItemSubstitutes,
    updateItemSubstitute
} from '@hk/core'

function createEmptyModel(): ItemSubstituteRow {
    return {
        itemId: undefined, itemCode: '', itemName: '', substituteItemId: undefined,
        substituteItemCode: '', substituteItemName: '', effectiveTime: '', status: '0', remark: ''
    }
}

export function useItemSubstitutes() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ItemSubstituteRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增物料替代料')
    const formModel = ref<ItemSubstituteRow>(createEmptyModel())
    const query = reactive<ItemSubstituteQuery>({
        pageNum: 1, pageSize: 10, itemCode: '', itemName: '', substituteItemCode: '',
        substituteItemName: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listItemSubstitutes(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取物料替代料失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增物料替代料'
        formModel.value = createEmptyModel()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑物料替代料'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getItemSubstitute(id)
            formModel.value = {...createEmptyModel(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取物料替代料详情失败'
        }
    }

    async function submitForm(payload: ItemSubstituteRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (payload.itemId === undefined) {
                throw new Error('请选择物料')
            }
            if (payload.substituteItemId === undefined) {
                throw new Error('请选择替代料')
            }
            if (payload.itemId === payload.substituteItemId) {
                throw new Error('物料与替代料不能相同')
            }
            if (!payload.effectiveTime) {
                throw new Error('请选择生效时间')
            }
            if (payload.id) {
                await updateItemSubstitute(payload)
            } else {
                await createItemSubstitute(payload)
            }
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料替代料失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id: string | number) {
        listError.value = ''
        try {
            await deleteItemSubstitute(id)
            await fetchRows()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除物料替代料失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, itemCode: '', itemName: '', substituteItemCode: '',
            substituteItemName: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
        fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
    }
}
