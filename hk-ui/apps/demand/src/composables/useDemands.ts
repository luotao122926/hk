import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyDemand, deleteDemand, getDemand, listDemands,
    saveDemand, showError, type DemandRow
} from '@hk/core'

export function useDemands() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<DemandRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyDemand())
    const formTitle = shallowRef('新增其他需求')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listDemands(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载其他需求失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增其他需求'
        formModel.value = createEmptyDemand()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑其他需求'
        formModel.value = {...createEmptyDemand(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getDemand(id)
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

    async function submitForm(payload: DemandRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (String(payload.demandRowId || '').length > 20) {
                throw new Error('需求行编号长度不能超过20个字符')
            }
            if (payload.planUnitId === null || payload.planUnitId === undefined || !String(payload.planUnitId).trim()) {
                throw new Error('计划单元编号不能为空')
            }
            if (String(payload.planUnitId || '').length > 20) {
                throw new Error('计划单元编号长度不能超过20个字符')
            }
            if (String(payload.demandVersion || '').length > 20) {
                throw new Error('需求版本长度不能超过20个字符')
            }
            if (!payload.demandStartDate) {
                throw new Error('需求开始时间不能为空')
            }
            if (!payload.demandEndDate) {
                throw new Error('需求完成时间不能为空')
            }
            if (payload.demandQty === null || payload.demandQty === undefined) {
                throw new Error('需求数量不能为空')
            }
            if (payload.demandQty !== null && payload.demandQty !== undefined && (!Number.isFinite(Number(payload.demandQty)) || Number(payload.demandQty) <= 0 || !/^\d{1,16}(?:\.\d{1,4})?$/.test(String(payload.demandQty)))) {
                throw new Error('需求数量必须大于0，且最多保留4位小数')
            }
            if (String(payload.customerRef || '').length > 2) {
                throw new Error('客户信息长度不能超过2个字符')
            }
            if (payload.priority !== null && payload.priority !== undefined && (!Number.isInteger(Number(payload.priority)) || Number(payload.priority) < 0 || Number(payload.priority) > 99)) {
                throw new Error('优先级必须为0至99的整数')
            }
            if (payload.demandStartDate && payload.demandEndDate && payload.demandStartDate > payload.demandEndDate) {
                throw new Error('需求开始时间不能晚于需求完成时间')
            }
            await saveDemand(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存其他需求失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteDemand(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除其他需求失败')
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
