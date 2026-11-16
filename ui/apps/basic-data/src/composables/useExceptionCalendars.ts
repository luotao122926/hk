import {computed, reactive, ref, shallowRef} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {
    createEmptyExceptionCalendar, deleteExceptionCalendar, getExceptionCalendar, listExceptionCalendars, saveExceptionCalendar,
    type ExceptionCalendarRow, showError
} from 'core'

export function useExceptionCalendars() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ExceptionCalendarRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyExceptionCalendar())
    const formTitle = shallowRef('新增异常日历')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listExceptionCalendars(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载异常日历失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formModel.value = createEmptyExceptionCalendar()
        formTitle.value = '新增异常日历'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptyExceptionCalendar(), id}
        formTitle.value = '编辑异常日历'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getExceptionCalendar(id)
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

    async function submitForm(payload: ExceptionCalendarRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.ruleCode.trim() || payload.ruleCode.length > 20) throw new Error('规则编码必填，最多20个字符')
            if (!payload.ruleName.trim() || payload.ruleName.length > 100) throw new Error('规则名称必填，最多100个字符')
            if (!payload.objectId || !payload.objectCode) throw new Error('请选择关联对象')
            if (!payload.timeRanges.trim() || payload.timeRanges.length > 2000) throw new Error('异常时间段必填，最多2000个字符')
            if (payload.recurrenceType === 'ONCE' && !payload.specificDate) throw new Error('请选择指定日期')
            if (payload.recurrenceType !== 'ONCE' && !payload.effectiveFrom) throw new Error('周期规则必须填写生效开始日期')
            if (payload.recurrenceType === 'WEEKLY' && (!payload.weekDay || payload.weekDay < 1 || payload.weekDay > 7)) throw new Error('星期几范围为1至7')
            if (payload.recurrenceType === 'MONTHLY' && (!payload.monthDay || payload.monthDay < 1 || payload.monthDay > 31)) throw new Error('每月几号范围为1至31')
            if (payload.effectiveFrom && payload.effectiveTo && payload.effectiveTo < payload.effectiveFrom) throw new Error('生效结束日期不能早于开始日期')
            await saveExceptionCalendar(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存异常日历失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteExceptionCalendar(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除异常日历失败')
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
