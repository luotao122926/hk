import {computed, reactive, ref, shallowRef} from 'vue'
import {
    type DataSourceConfigRow,
    createDataSourceConfig,
    deleteDataSourceConfig,
    getDataSourceConfig,
    listDataSourceConfigs,
    updateDataSourceConfig
} from '@hk/core'

function createEmptyDataSourceConfig(): DataSourceConfigRow {
    return {
        id: undefined,
        dataSourceKey: '',
        databaseType: 'mysql',
        url: '',
        username: '',
        password: '',
        driverClassName: 'com.mysql.cj.jdbc.Driver',
        minIdle: 1,
        maxActive: 20,
        maxWait: 60000,
        validationQuery: 'SELECT 1',
        status: '0',
        remark: ''
    }
}

export function useSystemDataSourceConfigs() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const errorMessage = shallowRef('')
    const rows = ref<DataSourceConfigRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增数据源')
    const formModel = ref<DataSourceConfigRow>(createEmptyDataSourceConfig())

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        dataSourceKey: '',
        databaseType: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchDataSourceConfigs() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listDataSourceConfigs(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取数据源配置失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增数据源'
        formModel.value = createEmptyDataSourceConfig()
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑数据源'
        const response = await getDataSourceConfig(id)
        formModel.value = {
            ...createEmptyDataSourceConfig(),
            ...response.data,
            password: ''
        }
        formOpen.value = true
    }

    async function submitForm(payload: DataSourceConfigRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.dataSourceKey?.trim()) throw new Error('请输入数据源键')
            if (!payload.url?.trim()) throw new Error('请输入 JDBC 连接地址')
            if (!payload.username?.trim()) throw new Error('请输入数据库用户名')
            if (!payload.driverClassName?.trim()) throw new Error('请输入驱动类名')
            if (!payload.id && !payload.password?.trim()) throw new Error('请输入数据库密码')

            if (payload.id) {
                await updateDataSourceConfig(payload)
            } else {
                await createDataSourceConfig(payload)
            }
            formOpen.value = false
            await fetchDataSourceConfigs()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存数据源配置失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removeDataSourceConfig(id: string | number) {
        await deleteDataSourceConfig(id)
        await fetchDataSourceConfigs()
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.dataSourceKey = ''
        query.databaseType = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        fetchDataSourceConfigs,
        openCreateForm,
        openEditForm,
        submitForm,
        removeDataSourceConfig,
        closeForm,
        resetFilters
    }
}
