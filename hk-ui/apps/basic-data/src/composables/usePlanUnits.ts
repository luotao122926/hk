import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyPlanUnit,
    deletePlanUnit,
    getPlanUnit,
    listPlanUnits,
    type PlanUnitRow,
    savePlanUnit,
    showError
} from '@hk/core'

export function usePlanUnits() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<PlanUnitRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyPlanUnit())
    const formTitle = shallowRef('新增计划单元')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listPlanUnits(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载计划单元失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增计划单元'
        formModel.value = createEmptyPlanUnit()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑计划单元'
        formModel.value = {...createEmptyPlanUnit(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getPlanUnit(id)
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

    async function submitForm(payload: PlanUnitRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.itemCode || !payload.planLocationCode || !payload.growthRule) {
                throw new Error('请选择物料、计划地点和建行规则')
            }
            await savePlanUnit(payload)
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
            await deletePlanUnit(id)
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




