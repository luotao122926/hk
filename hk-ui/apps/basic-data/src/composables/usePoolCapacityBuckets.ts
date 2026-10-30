import {runtimeEnv} from '@hk/config/runtime'
import {
    createEmptyPoolCapacityBucket,
    deletePoolCapacityBucket,
    getCommonEnumOptions,
    getPoolCapacityBucket,
    listPoolCapacityBuckets,
    type PoolCapacityBucketRow,
    savePoolCapacityBucket,
    showError
} from '@hk/core'
import {computed, reactive, ref, shallowRef} from 'vue'

export function usePoolCapacityBuckets() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<PoolCapacityBucketRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyPoolCapacityBucket())
    const formTitle = shallowRef('新增池产能桶')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listPoolCapacityBuckets(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载池产能桶失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增池产能桶'
        formModel.value = createEmptyPoolCapacityBucket()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑池产能桶'
        formModel.value = {...createEmptyPoolCapacityBucket(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getPoolCapacityBucket(id)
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

    async function submitForm(payload: PoolCapacityBucketRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.poolCode?.trim() || payload.poolCode.length > 20) {
                throw new Error('资源池编码必填且不能超过20个字符')
            }
            if (payload.poolName && payload.poolName.length > 100) {
                throw new Error('资源池名称不能超过100个字符')
            }
            if (!payload.bucketStartDate || !/^\d{4}-\d{2}-\d{2}$/.test(payload.bucketStartDate)) {
                throw new Error('请选择有效的时桶起始日期')
            }
            if (!payload.bucketGranularity?.trim() || payload.bucketGranularity.length > 10) {
                throw new Error('时桶粒度必填且不能超过10个字符')
            }
            const options = await getCommonEnumOptions('PlanBucketGranularity', runtimeEnv.prefixes.basicData, false)
            if (!options.some(option => option.value === payload.bucketGranularity)) {
                throw new Error('请选择有效的时桶粒度')
            }
            if (payload.availableHours == null || payload.availableHours === '') {
                throw new Error('可用量（小时）不能为空')
            }
            if (payload.availableHours != null && payload.availableHours !== '' && (!/^\d{1,12}(\.\d{1,4})?$/.test(String(payload.availableHours)) || Number(payload.availableHours) < 0)) {
                throw new Error('可用量（小时）取值无效，最多12位整数及4位小数')
            }
            if (payload.sourceType && payload.sourceType.length > 20) {
                throw new Error('来源不能超过20个字符')
            }
            await savePoolCapacityBucket(payload)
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
            await deletePoolCapacityBucket(id)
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
