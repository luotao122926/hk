import {DataType} from '@hk/core'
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
import {runtimeEnv} from '@hk/config/runtime'

const emptyColumn = (): ColumnRow => ({
    pageId: '',
    parentId: 0,
    columnCode: '',
    columnName: '',
    dataType: DataType.STRING,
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
    const pageOptionsHasMore = ref(false)
    const columnOptionsHasMore = ref(false)
    const pageOptionsLoadingMore = ref(false)
    const columnOptionsLoadingMore = ref(false)
    let pageOptionsPage = 1
    let columnOptionsPage = 1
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
        if (optionsLoaded) {
          return
        }
        if (optionsRequest) {
          return optionsRequest
        }

        optionsRequest = (async () => {
            const [pageResponse, columnResponse, enumTypes] = await Promise.all([
                listPageOptions(),
                listColumnOptions(),
                listCommonEnumTypes(runtimeEnv.prefixes.system)
            ])
            pageOptions.value = pageResponse.data || []
            columnOptions.value = columnResponse.data || []
            pageOptionsHasMore.value = pageResponse.hasMore === true
            columnOptionsHasMore.value = columnResponse.hasMore === true
            pageOptionsPage = pageResponse.pageNum || 1
            columnOptionsPage = columnResponse.pageNum || 1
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
            if (data.dataType === DataType.ENUM && !enumDataSources.value.includes(data.dataSource?.trim() || '')) {
                throw new Error('请选择有效的枚举数据来源')
            }
            const dataSource = data.dataSource?.trim() || ''
            if (data.dataType === DataType.ARRAY && !dataSource) {
                throw new Error('请至少配置一项静态数组数据来源')
            }
            if (data.dataType === DataType.API
                && (!dataSource.startsWith('/') || dataSource.startsWith('//')
                    || dataSource.includes('://') || dataSource.includes('..'))) {
                throw new Error('请输入有效的网关相对路径，例如 /system/user/options')
            }
            const payload = {
                ...data,
                columnCode: data.columnCode.trim(),
                columnName: data.columnName.trim(),
                dataType: data.dataType || DataType.STRING,
                dataSource: data.dataType === DataType.ENUM || data.dataType === DataType.ARRAY || data.dataType === DataType.API
                    ? dataSource : undefined,
                dataSourceParams: data.dataType === DataType.API ? data.dataSourceParams?.trim() || undefined : undefined,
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
        columnOptionsHasMore.value = response.hasMore === true
    }

    async function loadMorePageOptions() {
        if (pageOptionsLoadingMore.value || !pageOptionsHasMore.value) {
          return
        }
        pageOptionsLoadingMore.value = true
        try {
            const response = await listPageOptions({}, pageOptionsPage + 1)
            pageOptions.value = [...pageOptions.value, ...(response.data || [])]
            pageOptionsPage = response.pageNum || pageOptionsPage + 1
            pageOptionsHasMore.value = response.hasMore === true
        } finally {
            pageOptionsLoadingMore.value = false
        }
    }

    async function loadMoreColumnOptions() {
        if (columnOptionsLoadingMore.value || !columnOptionsHasMore.value) {
          return
        }
        columnOptionsLoadingMore.value = true
        try {
            const response = await listColumnOptions(columnOptionsPage + 1)
            columnOptions.value = [...columnOptions.value, ...(response.data || [])]
            columnOptionsPage = response.pageNum || columnOptionsPage + 1
            columnOptionsHasMore.value = response.hasMore === true
        } finally {
            columnOptionsLoadingMore.value = false
        }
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
        pageOptionsHasMore,
        columnOptionsHasMore,
        pageOptionsLoadingMore,
        columnOptionsLoadingMore,
        enumDataSources,
        loadOptions,
        fetchColumns,
        openCreateForm,
        openEditForm,
        submitForm,
        removeColumn,
        resetFilters,
        loadMorePageOptions,
        loadMoreColumnOptions,
        closeForm: () => {
            formOpen.value = false
        }
    }
}
