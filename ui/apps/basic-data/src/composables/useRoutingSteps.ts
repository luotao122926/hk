import {computed, reactive, ref, shallowRef} from 'vue'
import {createEmptyRoutingStep, deleteRoutingStep, getRoutingStep, listRoutingSteps,
    saveRoutingStep, showError, type RoutingStepRow} from 'core'

export function useRoutingSteps() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<RoutingStepRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyRoutingStep())
    const formTitle = shallowRef('新增工艺路径步骤')
    const hasRows = computed(() => rows.value.length > 0)
    let revision = 0

    async function fetchRows() {
        const current = ++revision
        loading.value = true
        try {
            const response = await listRoutingSteps(query)
            if (current === revision) {
                rows.value = response.rows || []
                total.value = response.total || 0
            }
        } catch (error) {
            if (current === revision) {
                void showError(error instanceof Error ? error.message : '加载工艺路径步骤失败')
            }
        } finally {
            if (current === revision) {
                loading.value = false
            }
        }
    }

    function openCreate() {
        formTitle.value = '新增工艺路径步骤'
        formModel.value = createEmptyRoutingStep()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string | number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑工艺路径步骤'
        formModel.value = {...createEmptyRoutingStep(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getRoutingStep(id)
            if (!response.data) {
                throw new Error('数据不存在或无权查看')
            }
            formModel.value = {...createEmptyRoutingStep(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '加载详情失败'
        } finally {
            detailLoading.value = false
        }
    }

    async function submitForm(payload: RoutingStepRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.routingId || !payload.operationId) {
                throw new Error('请选择工艺路径和工序')
            }
            const normalized = {...payload}
            const fields = [
                ['seqNo', '顺序号', 1, 9999],
                ['sandblastingNumber', '喷砂层数', 0, 2147483647],
                ['sandblastingTime', '喷砂时间（分钟）', 0, 2147483647],
                ['dryTime', '干燥时间（小时）', 0, 2147483647]
            ] as const
            for (const [key, label, min, max] of fields) {
                const raw = payload[key] as unknown
                const value = raw === '' || raw == null ? null : Number(raw)
                if ((key === 'seqNo' && value === null)
                    || (value !== null && (!Number.isInteger(value) || value < min || value > max))) {
                    throw new Error(`${label}必须为${min}至${max}的整数`)
                }
                normalized[key] = value
            }
            await saveRoutingStep(normalized)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存工艺路径步骤失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string | number) {
        if (!id) {
            return
        }
        try {
            await deleteRoutingStep(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除工艺路径步骤失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => Reflect.deleteProperty(query, key))
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle,
        formModel, hasRows, fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery}
}
