import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createIntegrationApi,
    deleteIntegrationApi,
    getIntegrationApi,
    type IntegrationApiRow,
    listIntegrationApis,
    updateIntegrationApi
} from '@hk/core'

function createEmptyIntegrationApi(): IntegrationApiRow {
    return {
        channelCode: '',
        channelName: '',
        apiCode: '',
        apiName: '',
        direction: 'OUTBOUND',
        operationType: 'PULL',
        requestMethod: 'POST',
        requestPath: '',
        baseUrl: '',
        requestHeaderParams: {},
        requestBodyParams: {},
        batchEnabled: false,
        batchParamPosition: 'BODY',
        batchNoParam: 'pageNo',
        batchSizeParam: 'pageSize',
        batchStartNo: 1,
        batchSize: 100,
        maxBatchCount: 1000,
        connectTimeout: 5000,
        readTimeout: 30000,
        sortOrder: 0,
        enabled: true,
        remark: ''
    }
}

export function useSystemIntegrationApis() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const errorMessage = shallowRef('')
    const rows = ref<IntegrationApiRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增系统接口')
    const formModel = ref<IntegrationApiRow>(createEmptyIntegrationApi())
    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        channelCode: '',
        apiCode: '',
        direction: '' as '' | 'INBOUND' | 'OUTBOUND',
        operationType: '' as '' | 'PULL' | 'PUSH'
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchApis() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listIntegrationApis(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取系统接口配置失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增系统接口'
        formModel.value = createEmptyIntegrationApi()
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑系统接口'
        const response = await getIntegrationApi(id)
        formModel.value = {...createEmptyIntegrationApi(), ...response.data}
        formOpen.value = true
    }

    async function submitForm(payload: IntegrationApiRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.channelCode.trim()) {
              throw new Error('请输入第三方系统编码')
            }
            if (!payload.apiCode.trim()) {
              throw new Error('请输入接口编码')
            }
            if (payload.id) {
              await updateIntegrationApi(payload)
            }
            else {
              await createIntegrationApi(payload)
            }
            formOpen.value = false
            await fetchApis()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存系统接口配置失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removeApi(id: string | number) {
        await deleteIntegrationApi(id)
        if (rows.value.length === 1 && query.pageNum > 1) {
          query.pageNum -= 1
        }
        await fetchApis()
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.channelCode = ''
        query.apiCode = ''
        query.direction = ''
        query.operationType = ''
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
        fetchApis,
        openCreateForm,
        openEditForm,
        submitForm,
        removeApi,
        closeForm,
        resetFilters
    }
}
