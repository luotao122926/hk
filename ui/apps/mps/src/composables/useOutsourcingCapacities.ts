import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyOutsourcingCapacity,
    type OutsourcingCapacityRow,
    deleteOutsourcingCapacity,
    getOutsourcingCapacity,
    listOutsourcingCapacities,
    saveOutsourcingCapacity,
    showError
} from 'core'

export function useOutsourcingCapacities() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<OutsourcingCapacityRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyOutsourcingCapacity())
    const formTitle = shallowRef('新增外协产能')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listOutsourcingCapacities(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载外协产能失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增外协产能'
        formModel.value = createEmptyOutsourcingCapacity()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string | number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑外协产能'
        formModel.value = {...createEmptyOutsourcingCapacity(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getOutsourcingCapacity(id)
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

    async function submitForm(payload: OutsourcingCapacityRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.supplierId) throw new Error('请选择厂家')
            if (!['FINITE', 'INFINITE'].includes(payload.capacityType)) throw new Error('请选择产能类型')
            if (payload.leadTimeDays === null || !Number.isInteger(payload.leadTimeDays) || payload.leadTimeDays < 0 || payload.leadTimeDays > 2147483647) throw new Error('周期必须为非负整数天数')
            if (payload.capacityType === 'FINITE') {
                if (!/^\d{1,14}(?:\.\d{1,6})?$/.test(String(payload.capacityValue ?? ''))) throw new Error('有限产能必须填写非负产能值，最多14位整数和6位小数')
                if (!payload.unit) throw new Error('有限产能必须选择单位')
            } else {
                payload = {...payload, capacityValue: null, unit: null}
            }
            await saveOutsourcingCapacity(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存外协产能失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string | number) {
        if (!id) {
            return
        }
        try {
            await deleteOutsourcingCapacity(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除外协产能失败')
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
