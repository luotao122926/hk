import {computed, reactive, ref, shallowRef} from 'vue'
import {
    type ColumnRow,
    createColumn,
    deleteColumn,
    getColumn,
    listColumnOptions,
    listColumns,
    listCommonEnumTypes,
    listPageOptions,
    type PageRow,
    updateColumn
} from '@hk/core'

const emptyColumn = (): ColumnRow => ({
    pageId: '',
    parentId: 0,
    columnCode: '',
    columnName: '',
    dataType: 'STRING',
    dataSource: '',
    dataSourceParams: '',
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
    const columnOptions = ref<ColumnRow[]>([])
    const enumDataSources = ref<string[]>([])
    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        pageId: '' as string | number,
        parentId: '' as string | number,
        columnCode: '',
        columnName: '',
        dataType: '',
        dataSource: '',
        status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)
    let optionsLoaded = false
    let optionsRequest: Promise<void> | null = null

    async function loadOptions() {
        if (optionsLoaded) return
        if (optionsRequest) return optionsRequest

        optionsRequest = (async () => {
            const [pageResponse, columnResponse, enumTypes] = await Promise.all([
                listPageOptions(),
                listColumnOptions(),
                listCommonEnumTypes()
            ])
            pageOptions.value = pageResponse.data || []
            columnOptions.value = columnResponse.data || []
            enumDataSources.value = enumTypes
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
            if (data.dataType === 'ENUM' && !enumDataSources.value.includes(data.dataSource?.trim() || '')) {
                throw new Error('请选择有效的枚举数据来源')
            }
            const dataSource = data.dataSource?.trim() || ''
            if (data.dataType === 'API'
                && (!dataSource.startsWith('/') || dataSource.startsWith('//')
                    || dataSource.includes('://') || dataSource.includes('..'))) {
                throw new Error('请输入有效的网关相对路径，例如 /system/user/options')
            }
            const payload = {
                ...data,
                columnCode: data.columnCode.trim(),
                columnName: data.columnName.trim(),
                dataType: data.dataType || 'STRING',
                dataSource: data.dataType === 'ENUM' || data.dataType === 'API' ? dataSource : undefined,
                dataSourceParams: data.dataType === 'API' ? data.dataSourceParams?.trim() || undefined : undefined,
                parentId: data.parentId || 0,
                pageId: data.pageId || undefined
            }
            payload.columnId ? await updateColumn(payload) : await createColumn(payload)
            formOpen.value = false
            await Promise.all([fetchColumns(), refreshColumnOptions()])
        } finally {
            saving.value = false
        }
    }

    async function removeColumn(id: string | number) {
        await deleteColumn(id)
        await Promise.all([fetchColumns(), refreshColumnOptions()])
    }

    async function refreshColumnOptions() {
        const response = await listColumnOptions()
        columnOptions.value = response.data || []
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageId = ''
        query.parentId = ''
        query.columnCode = ''
        query.columnName = ''
        query.dataType = ''
        query.dataSource = ''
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
        columnOptions,
        enumDataSources,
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

