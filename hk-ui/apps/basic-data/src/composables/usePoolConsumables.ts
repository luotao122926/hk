import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyPoolConsumable, deletePoolConsumable, getPoolConsumable, listPoolConsumables, savePoolConsumable,
    type PoolConsumableRow, showError
} from '@hk/core'

export function usePoolConsumables() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<PoolConsumableRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyPoolConsumable())
    const formTitle = shallowRef('新增资源池耗材消耗')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listPoolConsumables(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载资源池耗材消耗失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formModel.value = createEmptyPoolConsumable()
        formTitle.value = '新增资源池耗材消耗'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptyPoolConsumable(), id}
        formTitle.value = '编辑资源池耗材消耗'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getPoolConsumable(id)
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

    async function submitForm(payload: PoolConsumableRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            for (const [code, label] of [
                [payload.poolCode, '资源池'], [payload.consumableItemCode, '耗材备件']
            ] as const) {
                if (!code?.trim() || code.length > 20) {
                    throw new Error(label + '不能为空，编码最多20个字符')
                }
            }
            if (payload.outputItemCode && payload.outputItemCode.length > 20) {
                throw new Error('产出物料编码不能超过20个字符')
            }
            if (!payload.consumptionBaseType) {
                throw new Error('请选择消耗基数类型')
            }
            if (payload.consumptionRate == null || !/^\d{1,8}(\.\d{1,4})?$/.test(String(payload.consumptionRate))
                    || Number(payload.consumptionRate) <= 0) {
                throw new Error('消耗系数必须大于0，最多8位整数和4位小数')
            }
            if (payload.effectiveFrom && payload.effectiveTo && payload.effectiveTo < payload.effectiveFrom) {
                throw new Error('生效日期止不能早于生效日期起')
            }
            if (!['0', '1'].includes(payload.status)) {
                throw new Error('启停状态无效')
            }
            if (payload.remark && payload.remark.length > 500) {
                throw new Error('备注不能超过500个字符')
            }
            await savePoolConsumable(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存资源池耗材消耗失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deletePoolConsumable(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除资源池耗材消耗失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => Reflect.deleteProperty(query, key))
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {
        loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
        fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
    }
}

