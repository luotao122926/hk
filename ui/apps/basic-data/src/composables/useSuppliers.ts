import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptySupplier,
    type SupplierRow,
    deleteSupplier,
    getSupplier,
    listSuppliers,
    saveSupplier,
    getCommonEnumOptions,
    showError
} from 'core'
import {runtimeEnv} from 'config/runtime'

export function useSuppliers() {
    const typeLabels = ref<Record<string, string>>({})
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<SupplierRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptySupplier())
    const formTitle = shallowRef('新增供应商')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const [response, options] = await Promise.all([
                listSuppliers(query), getCommonEnumOptions('SupplierType', runtimeEnv.prefixes.basicData, false)
            ])
            typeLabels.value = Object.fromEntries(options.map(option => [String(option.value), option.label]))
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载供应商失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增供应商'
        formModel.value = createEmptySupplier()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑供应商'
        formModel.value = {...createEmptySupplier(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getSupplier(id)
            if (!response.data) {
                throw new Error('数据不存在或无权查看')
            }
            formModel.value = response.data
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载详情失败')
            formOpen.value = false
        } finally {
            detailLoading.value = false
        }
    }

    async function submitForm(payload: SupplierRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.supplierCode === null || payload.supplierCode === undefined || !String(payload.supplierCode).trim()) {
                throw new Error('供应商编码不能为空')
            }
            if (String(payload.supplierCode || '').length > 20) {
                throw new Error('供应商编码长度不能超过20个字符')
            }
            if (payload.supplierName === null || payload.supplierName === undefined || !String(payload.supplierName).trim()) {
                throw new Error('供应商名称不能为空')
            }
            if (String(payload.supplierName || '').length > 50) {
                throw new Error('供应商名称长度不能超过50个字符')
            }
            if (String(payload.supplierGrade || '').length > 10) {
                throw new Error('供应商等级长度不能超过10个字符')
            }
            await saveSupplier(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '保存供应商失败')
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteSupplier(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除供应商失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => delete query[key])
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {
        loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
        fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery, typeLabels
    }
}
