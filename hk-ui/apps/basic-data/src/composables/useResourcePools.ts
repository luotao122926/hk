import {runtimeEnv} from '@hk/config/runtime'
import {
    createEmptyResourcePool,
    deleteResourcePool,
    getCommonEnumOptions,
    getResourcePool,
    listResourcePools,
    type ResourcePoolRow,
    saveResourcePool,
    showError
} from '@hk/core'
import {computed, reactive, ref, shallowRef} from 'vue'

export function useResourcePools() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ResourcePoolRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyResourcePool())
    const formTitle = shallowRef('新增资源池')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listResourcePools(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载资源池失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增资源池'
        formModel.value = createEmptyResourcePool()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑资源池'
        formModel.value = {...createEmptyResourcePool(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getResourcePool(id)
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

    async function submitForm(payload: ResourcePoolRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.poolCode.trim() || payload.poolCode.length > 20) {
                throw new Error('资源池编码必填且不能超过20个字符')
            }
            if (!payload.poolName.trim() || payload.poolName.length > 50) {
                throw new Error('资源池名称必填且不能超过50个字符')
            }
            if (!payload.planLocationCode?.trim() || payload.planLocationCode.length > 20) {
                throw new Error('计划地点编码必填且不能超过20个字符')
            }
            const options = await getCommonEnumOptions('ResourcePoolType', runtimeEnv.prefixes.basicData, false)
            if (!options.some(option => option.value === payload.poolType)) {
                throw new Error('请选择有效的资源池类型')
            }
            if (!['是', '否'].includes(payload.criticalResourceFlag)) {
                throw new Error('是否类字段只能为是或否')
            }
            await saveResourcePool(payload)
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
            await deleteResourcePool(id)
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
