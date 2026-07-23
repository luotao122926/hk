import {computed, reactive, ref} from 'vue'
import {
    changeRoleStatus,
    createRole,
    deleteRole,
    getRole,
    getRoleDeptTree,
    getRoleResourceTree,
    listRoles,
    type RoleRow,
    type TreeNode,
    updateRole,
    updateRoleDataScope
} from '@hk/core'

function createEmptyRole(): RoleRow {
    return {
        roleId: undefined,
        roleName: '',
        roleKey: '',
        roleSort: 0,
        status: '0',
        remark: '',
        systemIds: [],
        menuIds: [],
        pageIds: [],
        btnIds: [],
        columnIds: [],
        resourceGrants: [],
        resourceKeys: [],
        deptIds: [],
        dataScope: '1'
    }
}

export function useSystemRoles() {
    const loading = ref(false)
    const saving = ref(false)
    const dataScopeSaving = ref(false)
    const errorMessage = ref('')
    const rows = ref<RoleRow[]>([])
    const total = ref(0)
    const formOpen = ref(false)
    const dataScopeOpen = ref(false)
    const formTitle = ref('新增角色')
    const formModel = ref<RoleRow>(createEmptyRole())
    const dataScopeModel = ref<RoleRow>(createEmptyRole())
    const resourceOptions = ref<TreeNode[]>([])
    const deptOptions = ref<TreeNode[]>([])

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        roleName: '',
        roleKey: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRoles() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listRoles(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取角色列表失败'
        } finally {
            loading.value = false
        }
    }

    async function loadResourceOptions(roleId?: string | number) {
        const response = await getRoleResourceTree(roleId)
        resourceOptions.value = response.resources || []
        return response.checkedKeys || []
    }

    async function toggleStatus(row: RoleRow) {
        const nextStatus = row.status === '0' ? '1' : '0'
        await changeRoleStatus(row.roleId || '', nextStatus)
        row.status = nextStatus
    }

    async function openCreateForm() {
        formTitle.value = '新增角色'
        const checkedKeys = await loadResourceOptions()
        formModel.value = {...createEmptyRole(), resourceKeys: checkedKeys}
        formOpen.value = true
    }

    async function openEditForm(roleId: string | number) {
        formTitle.value = '编辑角色'
        const [roleResponse, resourceResponse] = await Promise.all([
            getRole(roleId),
            getRoleResourceTree(roleId)
        ])
        resourceOptions.value = resourceResponse.resources || []
        formModel.value = {
            ...createEmptyRole(),
            ...roleResponse.data,
            resourceKeys: resourceResponse.checkedKeys || []
        }
        formOpen.value = true
    }

    async function openDataScope(roleId: string | number) {
        const [roleResponse, deptResponse] = await Promise.all([
            getRole(roleId),
            getRoleDeptTree(roleId)
        ])
        deptOptions.value = deptResponse.depts || []
        dataScopeModel.value = {
            ...createEmptyRole(),
            ...roleResponse.data,
            deptIds: deptResponse.checkedKeys || []
        }
        dataScopeOpen.value = true
    }

    async function submitForm(payload: RoleRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.roleName?.trim()) {
                throw new Error('请输入角色名称')
            }
            if (!payload.roleKey?.trim()) {
                throw new Error('请输入权限字符')
            }
            if (payload.roleId) {
                await updateRole(payload)
            } else {
                await createRole(payload)
            }
            formOpen.value = false
            await fetchRoles()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存角色失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function submitDataScope(payload: RoleRow) {
        dataScopeSaving.value = true
        errorMessage.value = ''
        try {
            await updateRoleDataScope(payload)
            dataScopeOpen.value = false
            await fetchRoles()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存数据权限失败'
            throw error
        } finally {
            dataScopeSaving.value = false
        }
    }

    async function removeRole(roleId: string | number) {
        await deleteRole(roleId)
        await fetchRoles()
    }

    function closeForm() {
        formOpen.value = false
    }

    function closeDataScope() {
        dataScopeOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.roleName = ''
        query.roleKey = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        dataScopeSaving,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        dataScopeOpen,
        formTitle,
        formModel,
        dataScopeModel,
        resourceOptions,
        deptOptions,
        fetchRoles,
        toggleStatus,
        openCreateForm,
        openEditForm,
        openDataScope,
        submitForm,
        submitDataScope,
        removeRole,
        closeForm,
        closeDataScope,
        resetFilters
    }
}
