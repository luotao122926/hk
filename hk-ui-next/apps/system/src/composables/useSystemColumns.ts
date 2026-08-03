import {computed, reactive, ref, shallowRef} from 'vue'
import {
    type ColumnRow,
    createColumn,
    deleteColumn,
    getColumn,
    listColumns,
    listPageOptions,
    type PageRow,
    updateColumn
} from '@hk/core'

const emptyColumn = (): ColumnRow => ({
    pageId: '',
    columnCode: '',
    columnName: '',
    orderNum: 0,
    status: '0',
    remark: ''
})

export function useSystemColumns() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const errorMessage = shallowRef('')
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增列')
    const rows = ref<ColumnRow[]>([])
    const formModel = ref<ColumnRow>(emptyColumn())
    const pageOptions = ref<PageRow[]>([])
    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        pageId: '' as string | number,
        columnCode: '',
        columnName: '',
        status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)
    let optionsLoaded = false
    let optionsRequest: Promise<void> | null = null

    async function loadOptions() {
        if (optionsLoaded) return
        if (optionsRequest) return optionsRequest

        optionsRequest = (async () => {
            const response = await listPageOptions()
            pageOptions.value = response.data || []
            optionsLoaded = true
        })()
        try {
            await optionsRequest
        } finally {
            optionsRequest = null
        }
    }

    async function fetchColumns() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listColumns(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取列列表失败'
        } finally {
            loading.value = false
        }
    }

    async function openCreateForm() {
        await loadOptions()
        formTitle.value = '新增列'
        formModel.value = emptyColumn()
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        const [, response] = await Promise.all([
            loadOptions(),
            getColumn(id)
        ])
        formTitle.value = '编辑列'
        formModel.value = {...emptyColumn(), ...response.data}
        formOpen.value = true
    }

    async function submitForm(data: ColumnRow) {
        saving.value = true
        try {
            const payload = {
                ...data,
                columnCode: data.columnCode.trim(),
                columnName: data.columnName.trim(),
                pageId: data.pageId || undefined
            }
            payload.columnId ? await updateColumn(payload) : await createColumn(payload)
            formOpen.value = false
            await fetchColumns()
        } finally {
            saving.value = false
        }
    }

    async function removeColumn(id: string | number) {
        await deleteColumn(id)
        await fetchColumns()
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageId = ''
        query.columnCode = ''
        query.columnName = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        errorMessage,
        total,
        rows,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        pageOptions,
        loadOptions,
        fetchColumns,
        openCreateForm,
        openEditForm,
        submitForm,
        removeColumn,
        resetFilters,
        closeForm: () => {
            formOpen.value = false
        }
    }
}
