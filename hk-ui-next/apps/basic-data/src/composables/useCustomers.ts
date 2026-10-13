import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createCustomer,
    type CustomerQuery,
    type CustomerRow,
    deleteCustomer,
    getCustomer,
    listCustomers,
    updateCustomer
} from '@hk/core'

const CONTACT_PHONE_PATTERN = /^(?:\+?[0-9]{1,4}[- ]?)?[0-9]{6,15}$/

function createEmptyCustomer(): CustomerRow {
    return {
        customerCode: '', customerName: '', customerLevel: '', contactPhone: '',
        address: '', status: '0', remark: ''
    }
}

export function useCustomers() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<CustomerRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增客户')
    const formModel = ref<CustomerRow>(createEmptyCustomer())
    const query = reactive<CustomerQuery>({
        pageNum: 1, pageSize: 10, customerCode: '', customerName: '',
        customerLevel: '', contactPhone: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchCustomers() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listCustomers(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取客户列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增客户'
        formModel.value = createEmptyCustomer()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑客户'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getCustomer(id)
            formModel.value = {...createEmptyCustomer(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取客户详情失败'
        }
    }

    async function submitForm(payload: CustomerRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.customerCode.trim()) {
              throw new Error('请输入客户编码')
            }
            if (!payload.customerName.trim()) {
              throw new Error('请输入客户名称')
            }
            if (!payload.customerLevel.trim()) {
              throw new Error('请输入客户等级')
            }
            if (!CONTACT_PHONE_PATTERN.test(payload.contactPhone.trim())) {
                throw new Error('联系方式格式不正确，请输入区号和手机号，例如+86-13800138000')
            }
            if (payload.id) {
              await updateCustomer(payload)
            }
            else {
              await createCustomer(payload)
            }
            formOpen.value = false
            await fetchCustomers()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存客户失败'
        } finally {
            saving.value = false
        }
    }

    async function removeCustomer(id: string | number) {
        listError.value = ''
        try {
            await deleteCustomer(id)
            await fetchCustomers()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除客户失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, customerCode: '', customerName: '',
            customerLevel: '', contactPhone: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchCustomers, openCreateForm, openEditForm, submitForm, removeCustomer, closeForm, resetFilters
    }
}
