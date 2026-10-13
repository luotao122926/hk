import {computed, reactive, ref, shallowRef} from 'vue'
import {createTool, deleteTool, getTool, listTools, type ToolQuery, type ToolRow, updateTool} from '@hk/core'

function createEmptyTool(): ToolRow {
    return {toolCode: '', toolName: '', arrivalTime: '', status: '0', remark: ''}
}

export function useTools() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ToolRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增工具')
    const formModel = ref<ToolRow>(createEmptyTool())
    const query = reactive<ToolQuery>({pageNum: 1, pageSize: 10, toolCode: '', toolName: '', status: ''})
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchTools() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listTools(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取工具列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增工具'
        formModel.value = createEmptyTool()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑工具'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getTool(id)
            formModel.value = {...createEmptyTool(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取工具详情失败'
        }
    }

    async function submitForm(payload: ToolRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.toolCode.trim()) {
              throw new Error('请输入工具代码')
            }
            if (!payload.toolName.trim()) {
              throw new Error('请输入工具名称')
            }
            if (!payload.arrivalTime) {
              throw new Error('请选择到货时间')
            }
            if (payload.id) {
              await updateTool(payload)
            }
            else {
              await createTool(payload)
            }
            formOpen.value = false
            await fetchTools()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存工具失败'
        } finally {
            saving.value = false
        }
    }

    async function removeTool(id: string | number) {
        listError.value = ''
        try {
            await deleteTool(id)
            await fetchTools()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除工具失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {pageNum: 1, pageSize: 10, toolCode: '', toolName: '', status: ''})
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchTools, openCreateForm, openEditForm, submitForm, removeTool, closeForm, resetFilters
    }
}
