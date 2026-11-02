import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyTransferPath, deleteTransferPath, getTransferPath, listTransferPaths, saveTransferPath,
    type TransferPathRow, showError
} from '@hk/core'

function quantityKey(value: number | string) {
    const [integer, fraction = ''] = String(value).split('.')
    return integer.padStart(16, '0') + fraction.padEnd(4, '0')
}

export function useTransferPaths() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<TransferPathRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyTransferPath())
    const formTitle = shallowRef('新增转运路径')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listTransferPaths(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载转运路径失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formModel.value = createEmptyTransferPath()
        formTitle.value = '新增转运路径'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptyTransferPath(), id}
        formTitle.value = '编辑转运路径'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getTransferPath(id)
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

    async function submitForm(payload: TransferPathRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            for (const [code, label] of [
                [payload.fromPlanLocation, '来源计划地点'],
                [payload.toPlanLocation, '终点计划地点'],
                [payload.itemCode, '物料']
            ] as const) {
                if (!code?.trim() || code.length > 20) {
                    throw new Error(label + '不能为空，编码最多20个字符')
                }
            }
            if (payload.fromPlanLocation.trimEnd().toLowerCase() === payload.toPlanLocation.trimEnd().toLowerCase()) {
                throw new Error('来源计划地点与终点计划地点不能相同')
            }
            if (payload.transitTimeDays == null || !/^\d{1,5}(\.\d{1,4})?$/.test(String(payload.transitTimeDays))
                    || Number(payload.transitTimeDays) <= 0) {
                throw new Error('转运时长必须大于0，最多5位整数和4位小数')
            }
            for (const [value, digits, label] of [
                [payload.unitTransferCost, 8, '单位转运成本'],
                [payload.minTransferQty, 16, '最小转运批量'],
                [payload.maxTransferQty, 16, '最大转运批量']
            ] as const) {
                if (value != null && value !== '' && !new RegExp('^\\d{1,' + digits + '}(\\.\\d{1,4})?$').test(String(value))) {
                    throw new Error(label + '必须为非负数，最多' + digits + '位整数和4位小数')
                }
            }
            if (payload.minTransferQty != null && payload.minTransferQty !== ''
                    && payload.maxTransferQty != null && payload.maxTransferQty !== ''
                    && quantityKey(payload.maxTransferQty) < quantityKey(payload.minTransferQty)) {
                throw new Error('最大转运批量不能小于最小转运批量')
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
            await saveTransferPath(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存转运路径失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteTransferPath(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除转运路径失败')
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

