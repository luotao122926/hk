import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyProcessSegment,
    type ProcessSegmentRow,
    deleteProcessSegment,
    getProcessSegment,
    listProcessSegments,
    saveProcessSegment,
    showError
} from 'core'

export function useProcessSegments() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ProcessSegmentRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyProcessSegment())
    const formTitle = shallowRef('新增工艺段')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listProcessSegments(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载工艺段失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增工艺段'
        formModel.value = createEmptyProcessSegment()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: string | number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑工艺段'
        formModel.value = {...createEmptyProcessSegment(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getProcessSegment(id)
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

    async function submitForm(payload: ProcessSegmentRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.orgCode?.trim()) throw new Error('请选择组织')
            if (payload.orgCode.length > 20) throw new Error('组织编码不能超过20个字符')
            if (!payload.processSegmentCode?.trim()) throw new Error('工艺段编码不能为空')
            if (payload.processSegmentCode.length > 20) throw new Error('工艺段编码不能超过20个字符')
            if (!payload.processSegmentName?.trim()) throw new Error('工艺段名称不能为空')
            if (payload.processSegmentName.length > 50) throw new Error('工艺段名称不能超过50个字符')
            await saveProcessSegment(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存工艺段失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: string | number) {
        if (!id) {
            return
        }
        try {
            await deleteProcessSegment(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除工艺段失败')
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
