import {computed, reactive, ref, shallowRef} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {
    createEmptyHolidayRule, deleteHolidayRule, getHolidayRule, listHolidayRules, saveHolidayRule,
    getCommonEnumOptions, type HolidayRuleRow, showError
} from '@hk/core'

export function useHolidayRules() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<HolidayRuleRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyHolidayRule())
    const formTitle = shallowRef('新增假日规则')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listHolidayRules(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载假日规则失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formModel.value = createEmptyHolidayRule()
        formTitle.value = '新增假日规则'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptyHolidayRule(), id}
        formTitle.value = '编辑假日规则'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getHolidayRule(id)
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

    async function submitForm(payload: HolidayRuleRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.orgCode == null || String(payload.orgCode).trim() === '') {
                throw new Error('组织编码不能为空')
            }
            if (payload.orgCode && payload.orgCode.length > 20) {
                throw new Error('组织编码不能超过20个字符')
            }
            if (payload.holidayRule && payload.holidayRule.length > 100) {
                throw new Error('规则不能超过100个字符')
            }
            if (payload.isHolidayFlag == null || String(payload.isHolidayFlag).trim() === '') {
                throw new Error('是否假日不能为空')
            }
            if (payload.isHolidayFlag && payload.isHolidayFlag.length > 2) {
                throw new Error('是否假日不能超过2个字符')
            }
            const isHolidayFlagOptions = await getCommonEnumOptions('YesNoFlag', runtimeEnv.prefixes.basicData, false)
            if (!isHolidayFlagOptions.some(option => option.value === payload.isHolidayFlag)) {
                throw new Error('是否假日无效')
            }
            if (payload.remark && payload.remark.length > 500) {
                throw new Error('备注不能超过500个字符')
            }
            await saveHolidayRule(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存假日规则失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteHolidayRule(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除假日规则失败')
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
