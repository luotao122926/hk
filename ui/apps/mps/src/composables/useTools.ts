import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyTool,
    type ToolRow,
    deleteTool,
    getTool,
    listTools,
    saveTool,
    showError
} from 'core'

export function useTools() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ToolRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyTool())
    const formTitle = shallowRef('新增模具工装')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listTools(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载模具工装失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增模具工装'
        formModel.value = createEmptyTool()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑模具工装'
        formModel.value = {...createEmptyTool(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getTool(id)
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

    async function submitForm(payload: ToolRow) {
        if (saving.value || detailLoading.value) return
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.toolCode === null || payload.toolCode === undefined || !String(payload.toolCode).trim()) {
                throw new Error('模具工装编码不能为空')
            }
            if (String(payload.toolCode || '').length > 20) {
                throw new Error('模具工装编码长度不能超过20个字符')
            }
            if (payload.toolName === null || payload.toolName === undefined || !String(payload.toolName).trim()) {
                throw new Error('模具工装名称不能为空')
            }
            if (String(payload.toolName || '').length > 100) {
                throw new Error('模具工装名称长度不能超过100个字符')
            }
            if (!['MOLD', 'FIXTURE'].includes(payload.toolType)) throw new Error('请选择类型')
            if (payload.availableQty === null || !Number.isSafeInteger(payload.availableQty) || payload.availableQty < 0 || payload.availableQty > 2147483647) throw new Error('可用数量必须为非负整数且不超过2147483647')
            if (payload.productionRatio !== null && (!Number.isFinite(payload.productionRatio) || payload.productionRatio <= 0)) throw new Error('投产比必须大于零')
            await saveTool(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存模具工装失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteTool(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除模具工装失败')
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
