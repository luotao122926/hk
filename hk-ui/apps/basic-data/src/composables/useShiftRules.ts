import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyShiftRule, deleteShiftRule, getShiftRule, listShiftRules, saveShiftRule,
    type ShiftRuleRow, showError
} from '@hk/core'

export function useShiftRules() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ShiftRuleRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyShiftRule())
    const formTitle = shallowRef('新增班次规则')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listShiftRules(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载班次规则失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formModel.value = createEmptyShiftRule()
        formTitle.value = '新增班次规则'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptyShiftRule(), id}
        formTitle.value = '编辑班次规则'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getShiftRule(id)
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

    async function submitForm(payload: ShiftRuleRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.poolCode == null || String(payload.poolCode).trim() === '') {
                throw new Error('资源池编码不能为空')
            }
            if (payload.poolCode && payload.poolCode.length > 20) {
                throw new Error('资源池编码不能超过20个字符')
            }
            if (payload.startDate && !/^\d{4}-\d{2}-\d{2}$/.test(payload.startDate)) {
                throw new Error('起始日期格式无效')
            }
            if (payload.endDate && !/^\d{4}-\d{2}-\d{2}$/.test(payload.endDate)) {
                throw new Error('截止日期格式无效')
            }
            if (payload.shiftHoursPerDay == null || String(payload.shiftHoursPerDay).trim() === '') {
                throw new Error('每天班次时长（小时）不能为空')
            }
            if (!/^\d{1,5}(\.\d{1,4})?$/.test(String(payload.shiftHoursPerDay)) || Number(payload.shiftHoursPerDay) <= 0) {
                throw new Error('每天班次时长（小时）必须大于0，最多5位整数和4位小数')
            }
            if (payload.startDate && payload.endDate && payload.endDate < payload.startDate) {
                throw new Error('截止日期不能早于起始日期')
            }
            if (payload.remark && payload.remark.length > 500) {
                throw new Error('备注不能超过500个字符')
            }
            await saveShiftRule(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存班次规则失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteShiftRule(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除班次规则失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => Reflect.deleteProperty(query, key))
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {
        loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
        fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
    }
}
