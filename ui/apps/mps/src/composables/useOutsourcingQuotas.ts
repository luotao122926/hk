import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyOutsourcingQuota,
    type OutsourcingQuotaRow,
    deleteOutsourcingQuota,
    getOutsourcingQuota,
    listOutsourcingQuotas,
    saveOutsourcingQuota,
    showError
} from 'core'

export function useOutsourcingQuotas() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<OutsourcingQuotaRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyOutsourcingQuota())
    const formTitle = shallowRef('新增外协限额')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listOutsourcingQuotas(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载外协限额失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增外协限额'
        formModel.value = createEmptyOutsourcingQuota()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string | number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑外协限额'
        formModel.value = {...createEmptyOutsourcingQuota(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getOutsourcingQuota(id)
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

    async function submitForm(payload: OutsourcingQuotaRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.companyCode || !payload.companyCode.trim()) throw new Error('请选择公司')
            if (payload.companyCode.length > 20) throw new Error('公司编码不能超过20个字符')
            const amount = String(payload.monthlyLimit ?? '')
            if (!/^\d{1,14}(?:\.\d{1,6})?$/.test(amount)) throw new Error('单月上限必须为非负数，最多14位整数和6位小数')
            if (!payload.unit) throw new Error('请选择单位')
            await saveOutsourcingQuota(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存外协限额失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string | number) {
        if (!id) {
            return
        }
        try {
            await deleteOutsourcingQuota(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除外协限额失败')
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
