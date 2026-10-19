import {computed, reactive, ref} from 'vue'
import {
    createDictType,
    deleteDictType,
    type DictTypeRow,
    getDictType,
    listDictTypes,
    refreshDictCache,
    updateDictType
} from '@hk/core'

function createEmptyDictType(): DictTypeRow {
    return {
        dictId: undefined,
        dictName: '',
        dictType: '',
        status: '0',
        remark: ''
    }
}

export function useSystemDictTypes() {
    const loading = ref(false)
    const saving = ref(false)
    const refreshing = ref(false)
    const errorMessage = ref('')
    const rows = ref<DictTypeRow[]>([])
    const total = ref(0)
    const formOpen = ref(false)
    const formTitle = ref('新增字典类型')
    const formModel = ref<DictTypeRow>(createEmptyDictType())

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        dictName: '',
        dictType: '',
        status: '',
        beginTime: '',
        endTime: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchDictTypes() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listDictTypes(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取字典类型失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增字典类型'
        formModel.value = createEmptyDictType()
        formOpen.value = true
    }

    async function openEditForm(dictId: string | number) {
        formTitle.value = '编辑字典类型'
        const response = await getDictType(dictId)
        formModel.value = {
            ...createEmptyDictType(),
            ...response.data
        }
        formOpen.value = true
    }

    async function submitForm(payload: DictTypeRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.dictName?.trim()) {
                throw new Error('请输入字典名称')
            }
            if (!payload.dictType?.trim()) {
                throw new Error('请输入字典类型')
            }
            if (payload.dictId) {
                await updateDictType(payload)
            } else {
                await createDictType(payload)
            }
            formOpen.value = false
            await fetchDictTypes()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存字典类型失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removeDictType(dictId: string | number) {
        await deleteDictType(dictId)
        await fetchDictTypes()
    }

    async function refreshCache() {
        refreshing.value = true
        errorMessage.value = ''
        try {
            await refreshDictCache()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '刷新字典缓存失败'
            throw error
        } finally {
            refreshing.value = false
        }
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.dictName = ''
        query.dictType = ''
        query.status = ''
        query.beginTime = ''
        query.endTime = ''
    }

    return {
        loading,
        saving,
        refreshing,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        fetchDictTypes,
        openCreateForm,
        openEditForm,
        submitForm,
        removeDictType,
        refreshCache,
        closeForm,
        resetFilters
    }
}

