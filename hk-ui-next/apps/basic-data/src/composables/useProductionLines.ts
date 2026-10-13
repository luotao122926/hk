import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createProductionLine,
    deleteProductionLine,
    getProductionLine,
    listProductionLines,
    type ProductionLineQuery,
    type ProductionLineRow,
    updateProductionLine
} from '@hk/core'

function createEmptyProductionLine(): ProductionLineRow {
    return {lineCode: '', lineName: '', orgId: undefined, orgCode: '', orgName: '', status: '0', remark: ''}
}

export function useProductionLines() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ProductionLineRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增产线')
    const formModel = ref<ProductionLineRow>(createEmptyProductionLine())
    const query = reactive<ProductionLineQuery>({
        pageNum: 1, pageSize: 10, lineCode: '', lineName: '', orgCode: '', orgName: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchProductionLines() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listProductionLines(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取产线列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增产线'
        formModel.value = createEmptyProductionLine()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑产线'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getProductionLine(id)
            formModel.value = {...createEmptyProductionLine(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取产线详情失败'
        }
    }

    async function submitForm(payload: ProductionLineRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.lineCode.trim()) {
              throw new Error('请输入产线编码')
            }
            if (!payload.lineName.trim()) {
              throw new Error('请输入产线名称')
            }
            if (payload.orgId === undefined || payload.orgId === null) {
              throw new Error('请输入组织ID')
            }
            if (!payload.orgCode.trim()) {
              throw new Error('请输入组织编码')
            }
            if (payload.id) {
              await updateProductionLine(payload)
            }
            else {
              await createProductionLine(payload)
            }
            formOpen.value = false
            await fetchProductionLines()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存产线失败'
        } finally {
            saving.value = false
        }
    }

    async function removeProductionLine(id: string | number) {
        listError.value = ''
        try {
            await deleteProductionLine(id)
            await fetchProductionLines()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除产线失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1,
            pageSize: 10,
            lineCode: '',
            lineName: '',
            orgCode: '',
            orgName: '',
            status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchProductionLines, openCreateForm, openEditForm, submitForm, removeProductionLine, closeForm, resetFilters
    }
}
