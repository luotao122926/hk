import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyPlanParameter,
    deletePlanParameter,
    getPlanParameter,
    listPlanParameters,
    type PlanParameterRow,
    savePlanParameter,
    showError
} from '@hk/core'

export function usePlanParameters() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<PlanParameterRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyPlanParameter())
    const formTitle = shallowRef('新增计划参数')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listPlanParameters(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载计划参数失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增计划参数'
        formModel.value = createEmptyPlanParameter()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑计划参数'
        formModel.value = {...createEmptyPlanParameter(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getPlanParameter(id)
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

    async function submitForm(payload: PlanParameterRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.planUnitId || !payload.lotSizeRule || !payload.planBucketGranularity) {
                throw new Error('请选择计划单元、批量规则和时间粒度')
            }
            if (payload.lotSizeRule === 'FOQ' && (payload.lotSizeBase == null || payload.lotSizeBase === '')) {
                throw new Error('固定批量必须填写批量基数')
            }
            if (payload.lotSizeMax != null && payload.lotSizeBase != null
                && Number(payload.lotSizeMax) < Number(payload.lotSizeBase)) {
                throw new Error('最大批量不能小于批量基数')
            }
            if (Number(payload.safetyStockLevel) > 0 && Number(payload.safetyCoverageDays) > 0) {
                throw new Error('安全库存水位与安全覆盖天数不能同时生效')
            }
            await savePlanParameter(payload)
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
            await deletePlanParameter(id)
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




