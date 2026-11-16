import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyShiftGroupCalendarInstance, deleteShiftGroupCalendarInstance, getShiftGroupCalendarInstance, listShiftGroupCalendarInstances, saveShiftGroupCalendarInstance,
    type ShiftGroupCalendarInstanceRow, showError
} from 'core'

export function useShiftGroupCalendarInstances() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ShiftGroupCalendarInstanceRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyShiftGroupCalendarInstance())
    const formTitle = shallowRef('新增班组日历实例')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listShiftGroupCalendarInstances(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载班组日历实例失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formModel.value = createEmptyShiftGroupCalendarInstance()
        formTitle.value = '新增班组日历实例'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptyShiftGroupCalendarInstance(), id}
        formTitle.value = '编辑班组日历实例'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getShiftGroupCalendarInstance(id)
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

    async function submitForm(payload: ShiftGroupCalendarInstanceRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.calDate) throw new Error('日期不能为空')
            if (!payload.shiftRuleId) throw new Error('请选择班次规则')
            if ((payload.generatedAt || '').length > 2000) throw new Error('日期内可用时间不能超过2000个字符')
            if (payload.remark && payload.remark.length > 500) throw new Error('备注不能超过500个字符')
            await saveShiftGroupCalendarInstance(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存班组日历实例失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteShiftGroupCalendarInstance(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除班组日历实例失败')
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
