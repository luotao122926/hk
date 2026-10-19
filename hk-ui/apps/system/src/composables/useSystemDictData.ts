import {computed, reactive, ref} from 'vue'
import {
    createDictData,
    deleteDictData,
    type DictDataRow,
    type DictTypeRow,
    getDictData,
    getDictType,
    listDictData,
    listDictTypeOptions,
    updateDictData
} from '@hk/core'

function createEmptyDictData(dictType = ''): DictDataRow {
    return {
        dictCode: undefined,
        dictSort: 0,
        dictLabel: '',
        dictValue: '',
        dictType,
        cssClass: '',
        listClass: 'default',
        isDefault: 'N',
        status: '0',
        remark: ''
    }
}

export function useSystemDictData(dictId: string) {
    const loading = ref(false)
    const saving = ref(false)
    const errorMessage = ref('')
    const rows = ref<DictDataRow[]>([])
    const total = ref(0)
    const typeOptions = ref<DictTypeRow[]>([])
    const formOpen = ref(false)
    const formTitle = ref('新增字典数据')
    const formModel = ref<DictDataRow>(createEmptyDictData())

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        dictType: '',
        dictLabel: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)
    const currentType = computed(() => (
        typeOptions.value.find(option => option.dictType === query.dictType) || null
    ))

    async function loadCurrentType() {
        if (!dictId) {
            return
        }
        const response = await getDictType(dictId)
        query.dictType = response.data?.dictType || ''
    }

    async function loadTypeOptions() {
        const response = await listDictTypeOptions()
        typeOptions.value = response.data || []
    }

    async function fetchDictData() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listDictData(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取字典数据失败'
        } finally {
            loading.value = false
        }
    }

    async function initialize() {
        loading.value = true
        errorMessage.value = ''
        try {
            await loadTypeOptions()
            await loadCurrentType()
            await fetchDictData()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '初始化字典数据失败'
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增字典数据'
        formModel.value = createEmptyDictData(query.dictType)
        formOpen.value = true
    }

    async function openEditForm(dictCode: string | number) {
        formTitle.value = '编辑字典数据'
        const response = await getDictData(dictCode)
        formModel.value = {
            ...createEmptyDictData(query.dictType),
            ...response.data
        }
        formOpen.value = true
    }

    async function submitForm(payload: DictDataRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.dictType?.trim()) {
                throw new Error('请选择字典类型')
            }
            if (!payload.dictLabel?.trim()) {
                throw new Error('请输入数据标签')
            }
            if (!payload.dictValue?.trim()) {
                throw new Error('请输入数据键值')
            }
            if (payload.dictSort === undefined || payload.dictSort === null) {
                throw new Error('请输入数据排序')
            }
            if (payload.dictCode) {
                await updateDictData(payload)
            } else {
                await createDictData(payload)
            }
            formOpen.value = false
            await fetchDictData()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存字典数据失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removeDictData(dictCode: string | number) {
        await deleteDictData(dictCode)
        await fetchDictData()
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.dictLabel = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        errorMessage,
        rows,
        total,
        typeOptions,
        currentType,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        initialize,
        fetchDictData,
        openCreateForm,
        openEditForm,
        submitForm,
        removeDictData,
        closeForm,
        resetFilters
    }
}

