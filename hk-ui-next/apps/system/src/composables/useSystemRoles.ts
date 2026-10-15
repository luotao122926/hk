import {computed, reactive, ref, shallowRef} from 'vue'
import {
    changeRoleStatus,
    createRole,
    deleteRole,
    getRole,
    getRoleDeptTree,
    getRoleDataScopes,
    getDataScopeMetadata,
    type DataScopeRule,
    type DataScopeMetadata,
    getRoleResourceTree,
    getRoleTenantList,
    listAllocatedRoleUsers,
    listRoles,
    type RoleRow,
    type RoleUserRow,
    type TenantOption,
    type TreeNode,
    updateRole,
    updateRoleDataScope,
    updateRoleTenantScope
} from '@hk/core'
import {
    buildRoleResourceSelection,
    collectRoleResourceKeys,
    toggleRoleResourceKeys
} from '../utils/roleResourceSelection'

export interface RoleMemberSummary {
    rows: RoleUserRow[]
    total: number
    loading: boolean
    error: string
}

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
        tenantIds: [],
        dataScope: '1'
    }
}

export function useSystemRoles() {
    const loading = ref(false)
    const saving = ref(false)
    const dataScopeSaving = ref(false)
    const dataScopeLoading = shallowRef(false)
    const dataScopeReady = shallowRef(false)
    let dataScopeLoadVersion = 0
    const dataScopeError = shallowRef('')
    const dataScopeRules = ref<DataScopeRule[]>([])
    const dataScopeMetadata = ref<DataScopeMetadata>({pages: [], columns: []})
    const errorMessage = ref('')
    const rows = ref<RoleRow[]>([])
    const total = ref(0)
    const formOpen = ref(false)
    const dataScopeOpen = ref(false)
    const tenantScopeOpen = ref(false)
    const formTitle = ref('新增角色')
    const formModel = ref<RoleRow>(createEmptyRole())
    const dataScopeModel = ref<RoleRow>(createEmptyRole())
    const tenantScopeModel = ref<RoleRow>(createEmptyRole())
    const deptOptions = ref<TreeNode[]>([])
    const tenantOptions = ref<TenantOption[]>([])
    const tenantScopeSaving = shallowRef(false)
    const tenantScopeError = shallowRef('')
    const roleMembers = ref<Record<string, RoleMemberSummary>>({})
    const selectedRoleId = shallowRef<string | number | undefined>()
    const permissionRole = ref<RoleRow | null>(null)
    const permissionOptions = ref<TreeNode[]>([])
    const permissionKeys = ref<string[]>([])
    const permissionLoading = shallowRef(false)
    const permissionSaving = shallowRef(false)
    const permissionError = shallowRef('')
    const permissionStatus = shallowRef('')
    let memberLoadVersion = 0
    let permissionLoadVersion = 0

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        roleName: '',
        roleKey: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)
    const selectedRole = computed(() => rows.value.find(
        (row) => String(row.roleId) === String(selectedRoleId.value)
    ) || null)

    async function loadRoleMembers(items: RoleRow[]) {
        const version = ++memberLoadVersion
        const loadingState = {...roleMembers.value}
        items.forEach((role) => {
            if (role.roleId === undefined) {
                return
            }
            const key = String(role.roleId)
            loadingState[key] = {
                rows: loadingState[key]?.rows || [],
                total: loadingState[key]?.total || 0,
                loading: true,
                error: ''
            }
        })
        roleMembers.value = loadingState

        const summaries = await Promise.all(items.map(async (role) => {
            if (role.roleId === undefined) {
                return null
            }
            const key = String(role.roleId)
            try {
                const response = await listAllocatedRoleUsers({
                    pageNum: 1,
                    pageSize: 3,
                    roleId: role.roleId
                })
                return [key, {
                    rows: response.rows || [],
                    total: response.total || 0,
                    loading: false,
                    error: ''
                }] as const
            } catch (error) {
                return [key, {
                    rows: [],
                    total: 0,
                    loading: false,
                    error: error instanceof Error ? error.message : '获取角色用户失败'
                }] as const
            }
        }))

        if (version !== memberLoadVersion) {
            return
        }
        roleMembers.value = Object.fromEntries(summaries.filter((item) => item !== null))
    }

    async function selectRole(roleId: string | number) {
        const version = ++permissionLoadVersion
        selectedRoleId.value = roleId
        permissionLoading.value = true
        permissionError.value = ''
        permissionStatus.value = ''
        try {
            const [roleResponse, resourceResponse] = await Promise.all([
                getRole(roleId),
                getRoleResourceTree(roleId)
            ])
            if (version !== permissionLoadVersion) {
                return
            }
            permissionRole.value = {
                ...createEmptyRole(),
                ...roleResponse.data,
                resourceKeys: resourceResponse.checkedKeys || []
            }
            permissionOptions.value = resourceResponse.resources || []
            permissionKeys.value = resourceResponse.checkedKeys || []
        } catch (error) {
            if (version === permissionLoadVersion) {
                permissionError.value = error instanceof Error ? error.message : '获取角色权限失败'
            }
        } finally {
            if (version === permissionLoadVersion) {
                permissionLoading.value = false
            }
        }
    }

    async function fetchRoles() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listRoles(query)
            rows.value = response.rows || []
            total.value = response.total || 0
            const currentRole = rows.value.find(
                (row) => String(row.roleId) === String(selectedRoleId.value)
            )
            const nextRoleId = currentRole?.roleId ?? rows.value[0]?.roleId
            if (nextRoleId !== undefined) {
                void Promise.all([
                    loadRoleMembers(rows.value),
                    selectRole(nextRoleId)
                ])
            } else {
                memberLoadVersion += 1
                permissionLoadVersion += 1
                roleMembers.value = {}
                selectedRoleId.value = undefined
                permissionRole.value = null
                permissionOptions.value = []
                permissionKeys.value = []
            }
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取角色列表失败'
        } finally {
            loading.value = false
        }
    }

    async function toggleStatus(row: RoleRow) {
        const nextStatus = row.status === '0' ? '1' : '0'
        await changeRoleStatus(row.roleId || '', nextStatus)
        row.status = nextStatus
        if (String(row.roleId) === String(permissionRole.value?.roleId) && permissionRole.value) {
            permissionRole.value.status = nextStatus
        }
    }

    function togglePermission(node: TreeNode, checked: boolean) {
        permissionKeys.value = toggleRoleResourceKeys(
            permissionOptions.value,
            permissionKeys.value,
            node,
            checked
        )
        permissionStatus.value = ''
    }

    function toggleAllPermissions(checked: boolean) {
        permissionKeys.value = checked ? collectRoleResourceKeys(permissionOptions.value) : []
        permissionStatus.value = ''
    }

    async function resetPermissions() {
        if (selectedRoleId.value === undefined) {
            return
        }
        await selectRole(selectedRoleId.value)
    }

    async function savePermissions() {
        if (!permissionRole.value?.roleId) {
            return
        }
        permissionSaving.value = true
        permissionError.value = ''
        permissionStatus.value = ''
        try {
            const payload: RoleRow = {
                ...permissionRole.value,
                ...buildRoleResourceSelection(permissionKeys.value)
            }
            await updateRole(payload)
            permissionRole.value = payload
            permissionStatus.value = '权限已保存'
        } catch (error) {
            permissionError.value = error instanceof Error ? error.message : '保存角色权限失败'
            throw error
        } finally {
            permissionSaving.value = false
        }
    }

    async function openCreateForm() {
        formTitle.value = '新增角色'
        formModel.value = {...createEmptyRole()}
        formOpen.value = true
    }

    async function openEditForm(roleId: string | number) {
        formTitle.value = '编辑角色'
        const roleResponse = await getRole(roleId)
        formModel.value = {
            ...createEmptyRole(),
            ...roleResponse.data
        }
        formOpen.value = true
    }

    async function openDataScope(roleId: string | number) {
        const version = ++dataScopeLoadVersion
        dataScopeReady.value = false
        dataScopeOpen.value = true
        dataScopeLoading.value = true
        dataScopeError.value = ''
        dataScopeRules.value = []
        dataScopeMetadata.value = {pages: [], columns: []}
        dataScopeModel.value = {...createEmptyRole(), roleId}
        try {
            const [roleResponse, deptResponse, rulesResponse, metadataResponse] = await Promise.all([
                getRole(roleId, false), getRoleDeptTree(roleId, false), getRoleDataScopes(roleId), getDataScopeMetadata(roleId)
            ])
            if (version !== dataScopeLoadVersion || !dataScopeOpen.value || dataScopeModel.value.roleId !== roleId) {
                return
            }
            deptOptions.value = deptResponse.depts || []
            dataScopeModel.value = {...createEmptyRole(), ...roleResponse.data}
            dataScopeRules.value = rulesResponse.data || []
            dataScopeMetadata.value = metadataResponse.data || {pages: [], columns: []}
            dataScopeReady.value = true
        } catch (error) {
            if (version === dataScopeLoadVersion) {
                dataScopeError.value = error instanceof Error ? error.message : '加载数据权限失败'
            }
        } finally {
            if (version === dataScopeLoadVersion) {
                dataScopeLoading.value = false
            }
        }
    }

    async function openTenantScope(roleId: string | number) {
        tenantScopeError.value = ''
        const [roleResponse, tenantResponse] = await Promise.all([
            getRole(roleId),
            getRoleTenantList(roleId)
        ])
        tenantOptions.value = tenantResponse.tenants || []
        tenantScopeModel.value = {
            ...createEmptyRole(),
            ...roleResponse.data,
            tenantIds: tenantResponse.checkedKeys || []
        }
        tenantScopeOpen.value = true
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

    async function submitDataScope(payload: DataScopeRule[]) {
        dataScopeSaving.value = true
        dataScopeError.value = ''
        try {
            if (!dataScopeReady.value || !dataScopeModel.value.roleId) {
                throw new Error('角色尚未加载')
            }
            await updateRoleDataScope(dataScopeModel.value.roleId, payload)
            dataScopeOpen.value = false
            await fetchRoles()
        } catch (error) {
            dataScopeError.value = error instanceof Error ? error.message : '保存数据权限失败'
        } finally {
            dataScopeSaving.value = false
        }
    }

    async function submitTenantScope(payload: Pick<RoleRow, 'roleId' | 'tenantIds'>) {
        tenantScopeSaving.value = true
        tenantScopeError.value = ''
        try {
            await updateRoleTenantScope(payload)
            tenantScopeOpen.value = false
        } catch (error) {
            tenantScopeError.value = error instanceof Error ? error.message : '保存租户权限失败'
            throw error
        } finally {
            tenantScopeSaving.value = false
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
        dataScopeLoadVersion += 1
        dataScopeReady.value = false
        dataScopeOpen.value = false
        dataScopeError.value = ''
    }

    function closeTenantScope() {
        tenantScopeOpen.value = false
        tenantScopeError.value = ''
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
        dataScopeLoading,
        dataScopeReady,
        dataScopeRules,
        dataScopeMetadata,
        dataScopeError,
        tenantScopeSaving,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        dataScopeOpen,
        tenantScopeOpen,
        formTitle,
        formModel,
        dataScopeModel,
        tenantScopeModel,
        deptOptions,
        tenantOptions,
        tenantScopeError,
        roleMembers,
        selectedRoleId,
        selectedRole,
        permissionRole,
        permissionOptions,
        permissionKeys,
        permissionLoading,
        permissionSaving,
        permissionError,
        permissionStatus,
        fetchRoles,
        selectRole,
        toggleStatus,
        togglePermission,
        toggleAllPermissions,
        resetPermissions,
        savePermissions,
        openCreateForm,
        openEditForm,
        openDataScope,
        openTenantScope,
        submitForm,
        submitDataScope,
        submitTenantScope,
        removeRole,
        closeForm,
        closeDataScope,
        closeTenantScope,
        resetFilters
    }
}

