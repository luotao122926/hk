import {runtimeEnv} from '@hk/config/runtime'
import {
    createEmptyResource,
    deleteResource,
    getCommonEnumOptions,
    getResource,
    listResources,
    type ResourceRow,
    saveResource,
    showError
} from '@hk/core'
import {computed, reactive, ref, shallowRef} from 'vue'

export function useResources() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ResourceRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyResource())
    const formTitle = shallowRef('新增资源')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listResources(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载资源失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增资源'
        formModel.value = createEmptyResource()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑资源'
        formModel.value = {...createEmptyResource(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getResource(id)
            if (!response.data) {
                throw new Error('数据不存在或无权查看')
            }
            formModel.value = response.data
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '加载详情失败'
        } finally {
            detailLoading.value = false
        }
    }

    async function submitForm(payload: ResourceRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.resourceCode.trim() || payload.resourceCode.length > 20) {
                throw new Error('资源编码必填且不能超过20个字符')
            }
            if (!payload.resourceName.trim() || payload.resourceName.length > 50) {
                throw new Error('资源名称必填且不能超过50个字符')
            }
            if (!payload.poolCode?.trim() || payload.poolCode.length > 20) {
                throw new Error('资源池编码必填且不能超过20个字符')
            }
            const options = await getCommonEnumOptions('ResourceType', runtimeEnv.prefixes.basicData, false)
            if (!options.some(option => option.value === payload.resourceType)) {
                throw new Error('请选择有效的资源类型')
            }
            await saveResource(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存关系失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteResource(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除关系失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => delete query[key])
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {
        loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
        fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
    }
}
