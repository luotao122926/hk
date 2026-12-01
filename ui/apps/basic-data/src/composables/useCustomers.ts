import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyCustomer,
    type CustomerRow,
    deleteCustomer,
    getCustomer,
    listCustomers,
    saveCustomer,
    showError
} from 'core'

export function useCustomers() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<CustomerRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & { pageNum: number; pageSize: number }>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyCustomer())
    const formTitle = shallowRef('新增客户信息')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listCustomers(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载客户信息失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate() {
        formTitle.value = '新增客户信息'
        formModel.value = createEmptyCustomer()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formTitle.value = '编辑客户信息'
        formModel.value = {...createEmptyCustomer(), id}
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getCustomer(id)
            if (!response.data) {
                throw new Error('数据不存在或无权查看')
            }
            formModel.value = {...createEmptyCustomer(), ...response.data, customerWeight: response.data.customerWeight ?? 1}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '加载详情失败'
        } finally {
            detailLoading.value = false
        }
    }

    async function submitForm(payload: CustomerRow) {
        dialogError.value = ''
        saving.value = true
        try {
            if (payload.customerCode === null || payload.customerCode === undefined || !String(payload.customerCode).trim()) {
                throw new Error('客户编码不能为空')
            }
            if (String(payload.customerCode || '').length > 20) {
                throw new Error('客户编码长度不能超过20个字符')
            }
            if (payload.customerName === null || payload.customerName === undefined || !String(payload.customerName).trim()) {
                throw new Error('客户名称不能为空')
            }
            if (String(payload.customerName || '').length > 50) {
                throw new Error('客户名称长度不能超过50个字符')
            }
            if (String(payload.customerGrade || '').length > 10) {
                throw new Error('客户等级长度不能超过10个字符')
            }
            if (String(payload.contactPhone || '').length > 32) {
                throw new Error('联系方式长度不能超过32个字符')
            }
            if (String(payload.address || '').length > 500) {
                throw new Error('客户地址长度不能超过500个字符')
            }
            if (payload.contactPhone && !/^(?:\\+?[0-9]{1,4}[- ]?)?[0-9]{6,15}$/.test(payload.contactPhone)) {
                throw new Error('联系方式格式不正确')
            }
            const weightText = String(payload.customerWeight ?? '').trim()
            let customerWeight = payload.id ? undefined : 1
            if (weightText) {
                const weight = Number(weightText)
                if (!/^[+-]?(?:\d+(?:\.\d*)?|\.\d+)(?:e[+-]?\d+)?$/i.test(weightText)
                    || !Number.isInteger(weight) || weight < 0 || weight > 100) {
                    throw new Error('客户权重必须为0～100的整数')
                }
                customerWeight = weight
            }
            await saveCustomer({...payload, customerWeight})
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存客户信息失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteCustomer(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除客户信息失败')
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
