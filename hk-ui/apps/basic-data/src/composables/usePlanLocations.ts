import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyPlanLocation,
    deletePlanLocation,
    getPlanLocation,
    listPlanLocations,
    type PlanLocationRow,
    savePlanLocation,
    showError
} from '@hk/core'

export function usePlanLocations() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<PlanLocationRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyPlanLocation())
    const formTitle = shallowRef('新增计划地点')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listPlanLocations(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载计划地点失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增计划地点'
        formModel.value = createEmptyPlanLocation()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑计划地点'
        formModel.value = {...createEmptyPlanLocation(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getPlanLocation(id)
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

    async function submitForm(payload: PlanLocationRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.planLocationCode.trim() || payload.planLocationCode.length > 20) {
                throw new Error('计划地点代码必填且不能超过20个字符')
            }
            if (!payload.locationName.trim() || payload.locationName.length > 50) {
                throw new Error('地点名称必填且不能超过50个字符')
            }
            if ((payload.orgCode?.length || 0) > 20) {
                throw new Error('组织编码不能超过20个字符')
            }
            await savePlanLocation(payload)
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
            await deletePlanLocation(id)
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


