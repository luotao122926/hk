import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createOrganization,
    deleteOrganization,
    getOrganization,
    listOrganizationOptions,
    listOrganizations,
    type OrganizationQuery,
    type OrganizationRow,
    updateOrganization
} from '@hk/core'

function createEmptyOrganization(): OrganizationRow {
    return {orgCode: '', orgName: '', parentOrgCode: '', orgLevel: 1, enabledFlag: '是', status: '0', remark: ''}
}

export function useOrganizations() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<OrganizationRow[]>([])
    const options = ref<OrganizationRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增组织')
    const formModel = ref<OrganizationRow>(createEmptyOrganization())
    const query = reactive<OrganizationQuery>({pageNum: 1, pageSize: 10, orgCode: '', orgName: '', status: ''})
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchOrganizations() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listOrganizations(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取组织列表失败'
        } finally {
            loading.value = false
        }
    }

    async function fetchOrganizationOptions() {
        try {
            const response = await listOrganizationOptions()
            options.value = response.data || []
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取组织选项失败'
        }
    }

    function openCreateForm(parentOrgCode = '') {
        formTitle.value = !parentOrgCode ? '新增组织' : '新增子组织'
        formModel.value = {...createEmptyOrganization(), parentOrgCode}
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑组织'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getOrganization(id)
            formModel.value = {...createEmptyOrganization(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取组织详情失败'
        }
    }

    async function submitForm(payload: OrganizationRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.orgCode.trim()) {
                throw new Error('请输入组织代码')
            }
            if (!payload.orgName.trim()) {
                throw new Error('请输入组织名称')
            }
            if (payload.orgCode.length > 20 || payload.orgName.length > 50) {
                throw new Error('组织编码最多20字符，名称最多50字符')
            }
            if (!Number.isInteger(payload.orgLevel) || payload.orgLevel < 1 || payload.orgLevel > 99) {
                throw new Error('组织层级必须为1至99的整数')
            }
            if (!['是', '否'].includes(payload.enabledFlag)) {
                throw new Error('是否启用只能为是或否')
            }
            if (payload.parentOrgCode && payload.parentOrgCode.toLowerCase() === payload.orgCode.toLowerCase()) {
                throw new Error('上级组织不能选择当前组织')
            }
            if (payload.id) {
                await updateOrganization(payload)
            } else {
                await createOrganization(payload)
            }
            formOpen.value = false
            await Promise.all([fetchOrganizations(), fetchOrganizationOptions()])
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存组织失败'
        } finally {
            saving.value = false
        }
    }

    async function removeOrganization(id: string | number) {
        listError.value = ''
        try {
            await deleteOrganization(id)
            await Promise.all([fetchOrganizations(), fetchOrganizationOptions()])
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除组织失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {pageNum: 1, pageSize: 10, orgCode: '', orgName: '', status: ''})
    }

    return {
        loading, saving, listError, dialogError, rows, options, total, formOpen, formTitle, formModel, query,
        hasRows, fetchOrganizations, fetchOrganizationOptions, openCreateForm, openEditForm, submitForm,
        removeOrganization, closeForm, resetFilters
    }
}
