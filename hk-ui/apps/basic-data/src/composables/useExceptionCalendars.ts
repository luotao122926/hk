import {computed, reactive, ref, shallowRef} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
    createEmptyExceptionCalendar, deleteExceptionCalendar, getExceptionCalendar, listExceptionCalendars, saveExceptionCalendar,
    getCommonEnumOptions, type ExceptionCalendarRow, showError
} from '@hk/core'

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
            if (payload.resourceCode == null || String(payload.resourceCode).trim() === '') {
                throw new Error('资源编码不能为空')
            }
            if (payload.resourceCode && payload.resourceCode.length > 20) {
                throw new Error('资源编码不能超过20个字符')
            }
            if (payload.rule && payload.rule.length > 100) {
                throw new Error('规则不能超过100个字符')
            }
            if (payload.maintenanceHours == null || String(payload.maintenanceHours).trim() === '') {
                throw new Error('维护保养时长（小时）不能为空')
            }
            if (!/^\d{1,5}(\.\d{1,4})?$/.test(String(payload.maintenanceHours)) || Number(payload.maintenanceHours) < 0) {
                throw new Error('维护保养时长（小时）不能小于0，最多5位整数和4位小数')
            }
            if (payload.sourceType == null || String(payload.sourceType).trim() === '') {
                throw new Error('来源不能为空')
            }
            if (payload.sourceType && payload.sourceType.length > 20) {
                throw new Error('来源不能超过20个字符')
            }
            const sourceTypeOptions = await getCommonEnumOptions('ExceptionCalendarSourceType', runtimeEnv.prefixes.basicData, false)
            if (!sourceTypeOptions.some(option => option.value === payload.sourceType)) {
                throw new Error('来源无效')
            }
            if (payload.remark && payload.remark.length > 500) {
                throw new Error('备注不能超过500个字符')
            }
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
