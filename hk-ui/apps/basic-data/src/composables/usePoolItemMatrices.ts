import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyPoolItemMatrix,
    deletePoolItemMatrix,
    getPoolItemMatrix,
    listPoolItemMatrices,
    type PoolItemMatrixRow,
    savePoolItemMatrix,
    showError
} from '@hk/core'

export function usePoolItemMatrices() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<PoolItemMatrixRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyPoolItemMatrix())
    const formTitle = shallowRef('新增消耗矩阵')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listPoolItemMatrices(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载消耗矩阵失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增消耗矩阵'
        formModel.value = createEmptyPoolItemMatrix()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑消耗矩阵'
        formModel.value = {...createEmptyPoolItemMatrix(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getPoolItemMatrix(id)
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

    async function submitForm(payload: PoolItemMatrixRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.poolCode?.trim() || payload.poolCode.length > 20) {
                throw new Error('资源池编码必填且不能超过20个字符')
            }
            if (payload.poolName && payload.poolName.length > 100) {
                throw new Error('资源池名称不能超过100个字符')
            }
            if (!payload.itemCode?.trim() || payload.itemCode.length > 20) {
                throw new Error('物料编码必填且不能超过20个字符')
            }
            if (payload.itemName && payload.itemName.length > 100) {
                throw new Error('物料名称不能超过100个字符')
            }
            if (payload.stdHoursPerUnit == null || payload.stdHoursPerUnit === '') {
                throw new Error('单件标准工时不能为空')
            }
            if (payload.stdHoursPerUnit != null && payload.stdHoursPerUnit !== '' && (!/^\d{1,9}(\.\d{1,4})?$/.test(String(payload.stdHoursPerUnit)) || Number(payload.stdHoursPerUnit) <= 0)) {
                throw new Error('单件标准工时取值无效，最多9位整数及4位小数')
            }
            if (payload.setupTime != null && payload.setupTime !== '' && (!/^\d{1,9}(\.\d{1,4})?$/.test(String(payload.setupTime)) || Number(payload.setupTime) < 0)) {
                throw new Error('准备时间取值无效，最多9位整数及4位小数')
            }
            if (payload.yieldRate != null && payload.yieldRate !== '' && (!/^\d{1,5}(\.\d{1,4})?$/.test(String(payload.yieldRate)) || Number(payload.yieldRate) < 0 || Number(payload.yieldRate) > 1)) {
                throw new Error('良率取值无效，最多5位整数及4位小数，范围为0～1')
            }
            if (payload.changeoverCost != null && payload.changeoverCost !== '' && (!/^\d{1,12}(\.\d{1,4})?$/.test(String(payload.changeoverCost)) || Number(payload.changeoverCost) < 0)) {
                throw new Error('换型成本取值无效，最多12位整数及4位小数')
            }
            await savePoolItemMatrix(payload)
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
            await deletePoolItemMatrix(id)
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
