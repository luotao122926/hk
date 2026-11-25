import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptySupplyMethod, deleteSupplyMethod, getSupplyMethod, listSupplyMethods, saveSupplyMethod,
    type SupplyMethodRow, showError
} from 'core'

export function useSupplyMethods() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<SupplyMethodRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptySupplyMethod())
    const formTitle = shallowRef('新增物料供应方法')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listSupplyMethods(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载物料供应方法失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formModel.value = createEmptySupplyMethod()
        formTitle.value = '新增物料供应方法'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptySupplyMethod(), id}
        formTitle.value = '编辑物料供应方法'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getSupplyMethod(id)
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

    async function submitForm(payload: SupplyMethodRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.itemCode || payload.itemCode.length > 20) {
                throw new Error('请选择物料，编码最多20个字符')
            }
            if (!['MK', 'PU', 'TR'].includes(payload.methodType)) {
                throw new Error('请选择方法类型')
            }
            if (payload.methodType === 'MK') {
                if (!payload.bomVersion?.trim() || !payload.standardRoutingId?.trim() || payload.sourceCode?.trim()) {
                    throw new Error('制造类型必须填写BOM版本和标准工艺路线且来源编码为空')
                }
            } else if (!payload.sourceCode?.trim()) {
                throw new Error('采购或调拨类型必须填写来源编码')
            }
            for (const name of ['bomVersion', 'standardRoutingId', 'planLocationCode', 'sourceCode'] as const) {
                if (payload[name]?.length > 20) {
                    throw new Error('BOM版本、路线、地点和来源编码最多20个字符')
                }
            }
            for (const name of ['lotSizeMin', 'lotSizeInc', 'lotSizeMax'] as const) {
                const value = payload[name]
                if (value == null || !/^\d{1,16}(\.\d{1,4})?$/.test(String(value))) {
                    throw new Error('批量下限、增量、上限必须为非负数，最多16位整数和4位小数')
                }
            }
            if (Number(payload.lotSizeInc) <= 0 || Number(payload.lotSizeMax) < Number(payload.lotSizeMin)) {
                throw new Error('批量增量必须大于0，批量上限不能小于下限')
            }
            if (payload.yieldRate == null || !/^(0(\.\d{1,4})?|1(\.0{1,4})?)$/.test(String(payload.yieldRate))) {
                throw new Error('产出率必须在0至1之间，最多4位小数')
            }
            for (const [value, max, label] of [
                [payload.fixedLeadTimeDays, 999999999, '固定提前期'],
                [payload.methodPriority, 99, '优先级']
            ] as const) {
                if (value != null && (!Number.isInteger(Number(value)) || Number(value) < 0 || Number(value) > max)) {
                    throw new Error(label + '必须为范围内的非负整数')
                }
            }
            if (payload.effectiveFrom && payload.effectiveTo && payload.effectiveTo < payload.effectiveFrom) {
                throw new Error('生效日期止不能早于生效日期起')
            }
            if (!['Y', 'N'].includes(payload.defaultFlag) || !['0', '1'].includes(payload.status)) {
                throw new Error('是否默认或启停状态无效')
            }
            if (payload.remark && payload.remark.length > 500) {
                throw new Error('备注不能超过500个字符')
            }
            await saveSupplyMethod(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料供应方法失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteSupplyMethod(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除物料供应方法失败')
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


