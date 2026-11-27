import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyOperation,
    type OperationRow,
    deleteOperation,
    getOperation,
    listOperations,
    saveOperation,
    showError
} from 'core'

export function useOperations() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<OperationRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyOperation())
    const formTitle = shallowRef('新增工序')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listOperations(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载工序失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增工序'
        formModel.value = createEmptyOperation()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string | number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑工序'
        formModel.value = {...createEmptyOperation(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getOperation(id)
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

    async function submitForm(payload: OperationRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.operationCode === null || payload.operationCode === undefined || !String(payload.operationCode).trim()) {
                throw new Error('工序编码不能为空')
            }
            if (String(payload.operationCode || '').length > 20) {
                throw new Error('工序编码长度不能超过20个字符')
            }
            if (payload.operationName === null || payload.operationName === undefined || !String(payload.operationName).trim()) {
                throw new Error('工序名称不能为空')
            }
            if (String(payload.operationName || '').length > 50) {
                throw new Error('工序名称长度不能超过50个字符')
            }
            const sequenceValue = payload.seqNo as unknown
            const seqNo = sequenceValue === '' || sequenceValue === undefined || sequenceValue === null ? null : Number(sequenceValue)
            if (seqNo !== null && (!Number.isInteger(seqNo) || seqNo < 1 || seqNo > 2147483647)) {
                throw new Error('工序序号必须为正整数且不能超过2147483647')
            }
            await saveOperation({...payload, seqNo})
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存工序失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string | number) {
        if (!id) {
            return
        }
        try {
            await deleteOperation(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除工序失败')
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
