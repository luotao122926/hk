import {computed, reactive, ref, shallowRef} from 'vue'
import {
    type DataSourceConfigRow,
    type TenantRow,
    createTenant,
    deleteTenant,
    getTenant,
    listDataSourceConfigOptions,
    listTenants,
    updateTenant
} from '@hk/core'

function createEmptyTenant(): TenantRow {
    return {
        tenantId: undefined,
        tenantCode: '',
        tenantName: '',
        dataSourceKey: '',
        orderNum: 0,
        status: '0',
        remark: ''
    }
}

export function useSystemTenants() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const optionsLoading = shallowRef(false)
    const errorMessage = shallowRef('')
    const rows = ref<TenantRow[]>([])
    const dataSourceOptions = ref<DataSourceConfigRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增租户')
    const formModel = ref<TenantRow>(createEmptyTenant())

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        tenantCode: '',
        tenantName: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchTenants() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listTenants(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取租户列表失败'
        } finally {
            loading.value = false
        }
    }

    async function fetchDataSourceOptions() {
        optionsLoading.value = true
        try {
            const response = await listDataSourceConfigOptions()
            dataSourceOptions.value = response.data || []
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取数据源选项失败'
        } finally {
            optionsLoading.value = false
        }
    }

    async function openCreateForm() {
        formTitle.value = '新增租户'
        formModel.value = createEmptyTenant()
        await fetchDataSourceOptions()
        formOpen.value = true
    }

    async function openEditForm(tenantId: string | number) {
        formTitle.value = '编辑租户'
        const [tenantResponse] = await Promise.all([
            getTenant(tenantId),
            fetchDataSourceOptions()
        ])
        formModel.value = {
            ...createEmptyTenant(),
            ...tenantResponse.data
        }
        formOpen.value = true
    }

    async function submitForm(payload: TenantRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.tenantCode?.trim()) throw new Error('请输入租户编码')
            if (!payload.tenantName?.trim()) throw new Error('请输入租户名称')
            if (!payload.dataSourceKey?.trim()) throw new Error('请选择数据源键')

            if (payload.tenantId) {
                await updateTenant(payload)
            } else {
                await createTenant(payload)
            }
            formOpen.value = false
            await fetchTenants()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存租户失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removeTenant(tenantId: string | number) {
        await deleteTenant(tenantId)
        await fetchTenants()
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.tenantCode = ''
        query.tenantName = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        optionsLoading,
        errorMessage,
        rows,
        dataSourceOptions,
        total,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        fetchTenants,
        fetchDataSourceOptions,
        openCreateForm,
        openEditForm,
        submitForm,
        removeTenant,
        closeForm,
        resetFilters
    }
}
