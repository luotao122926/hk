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
        primaryItemCode: '', substituteItemCode: '', altPriority: 1, drawQty: 1,
        dmdUsageRule: '', effectiveFrom: '', effectiveTo: '', enabledFlag: '是', subExtraCost: null,
        status: '0', remark: ''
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
        pageNum: 1, pageSize: 10, primaryItemCode: '', substituteItemCode: '',
        status: ''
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
            if (!payload.primaryItemCode || !payload.substituteItemCode) {
                throw new Error('请选择主物料和替代物料')
            }
            if (payload.primaryItemCode.toLowerCase() === payload.substituteItemCode.toLowerCase()) {
                throw new Error('主物料与替代物料不能相同')
            }
            if (payload.primaryItemCode.length > 20 || payload.substituteItemCode.length > 20) {
                throw new Error('物料编码不能超过20字符')
            }
            if (!Number.isInteger(payload.altPriority) || payload.altPriority < 0 || payload.altPriority > 99) {
                throw new Error('优先序必须为0至99的整数')
            }
            if (!Number.isFinite(Number(payload.drawQty)) || Number(payload.drawQty) <= 0
                || !/^\d{1,5}(\.\d{1,4})?$/.test(String(payload.drawQty))) {
                throw new Error('用量比例必须大于0，最多5位整数和4位小数')
            }
            if (payload.subExtraCost != null && payload.subExtraCost !== ''
                && !/^-?\d{1,16}(\.\d{1,4})?$/.test(String(payload.subExtraCost))) {
                throw new Error('附加成本最多16位整数和4位小数')
            }
            if (payload.dmdUsageRule && payload.dmdUsageRule.length > 20) {
                throw new Error('需求用法编码不能超过20字符')
            }
            if (payload.effectiveFrom && payload.effectiveTo && payload.effectiveTo < payload.effectiveFrom) {
                throw new Error('失效日期不得早于生效日期')
            }
            payload.effectiveFrom = payload.effectiveFrom || undefined
            payload.effectiveTo = payload.effectiveTo || undefined
            payload.subExtraCost = payload.subExtraCost === '' ? null : payload.subExtraCost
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
            pageNum: 1, pageSize: 10, primaryItemCode: '', substituteItemCode: '',
            status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
        fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
    }
}
