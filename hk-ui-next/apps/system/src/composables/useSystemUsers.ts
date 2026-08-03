import {computed, reactive, ref} from 'vue'
import {
    changeUserStatus,
    createUser,
    deleteUser,
    type DeptNode,
    getUserAuthRoles,
    getUserForm,
    listDeptTree,
    listUsers,
    type PostOption,
    resetUserPassword,
    type RoleOption,
    updateUser,
    updateUserAuthRoles,
    type UserFormPayload,
    type UserRow
} from '@hk/core'

function createEmptyForm(): UserFormPayload {
    return {
        userId: undefined,
        deptId: undefined,
        userName: '',
        nickName: '',
        password: '',
        phonenumber: '',
        email: '',
        sex: '0',
        status: '0',
        remark: '',
        postIds: [],
        roleIds: []
    }
}

export function useSystemUsers() {
    const loading = ref(false)
    const saving = ref(false)
    const passwordSaving = ref(false)
    const roleSaving = ref(false)
    const errorMessage = ref('')
    const rows = ref<UserRow[]>([])
    const total = ref(0)

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        userName: '',
        phonenumber: '',
        status: ''
    })

    const formOpen = ref(false)
    const detailOpen = ref(false)
    const passwordOpen = ref(false)
    const roleOpen = ref(false)
    const formTitle = ref('新增用户')
    const formModel = ref<UserFormPayload>(createEmptyForm())
    const detailModel = ref<UserFormPayload | null>(null)
    const detailPostOptions = ref<PostOption[]>([])
    const detailRoleOptions = ref<RoleOption[]>([])
    const passwordTarget = ref<UserRow | null>(null)
    const roleTargetUser = ref<UserFormPayload | null>(null)
    const roleOptionsForUser = ref<RoleOption[]>([])
    const deptOptions = ref<DeptNode[]>([])
    const postOptions = ref<PostOption[]>([])
    const roleOptions = ref<RoleOption[]>([])

    const hasRows = computed(() => rows.value.length > 0)
    let deptOptionsLoaded = false
    let deptOptionsRequest: Promise<void> | null = null

    async function fetchUsers() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listUsers(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取用户列表失败'
        } finally {
            loading.value = false
        }
    }

    async function ensureDeptOptions() {
        if (deptOptionsLoaded) return
        if (deptOptionsRequest) return deptOptionsRequest

        deptOptionsRequest = (async () => {
            const response = await listDeptTree()
            deptOptions.value = response.data || []
            deptOptionsLoaded = true
        })()
        try {
            await deptOptionsRequest
        } finally {
            deptOptionsRequest = null
        }
    }

    async function toggleStatus(row: UserRow) {
        const nextStatus = row.status === '0' ? '1' : '0'
        await changeUserStatus(row.userId, nextStatus)
        row.status = nextStatus
    }

    async function openCreateForm() {
        formTitle.value = '新增用户'
        formModel.value = createEmptyForm()
        const [, response] = await Promise.all([
            ensureDeptOptions(),
            getUserForm()
        ])
        postOptions.value = response.posts || []
        roleOptions.value = response.roles || []
        formOpen.value = true
    }

    async function openEditForm(userId: string | number) {
        formTitle.value = '编辑用户'
        const [, response] = await Promise.all([
            ensureDeptOptions(),
            getUserForm(userId)
        ])
        postOptions.value = response.posts || []
        roleOptions.value = response.roles || []
        formModel.value = {
            ...createEmptyForm(),
            ...response.data,
            postIds: response.postIds || response.data?.postIds || [],
            roleIds: response.roleIds || response.data?.roleIds || []
        }
        formOpen.value = true
    }

    async function openDetail(userId: string | number) {
        const response = await getUserForm(userId)
        detailPostOptions.value = response.posts || []
        detailRoleOptions.value = response.roles || []
        detailModel.value = {
            ...createEmptyForm(),
            ...response.data,
            postIds: response.postIds || response.data?.postIds || [],
            roleIds: response.roleIds || response.data?.roleIds || []
        }
        detailOpen.value = true
    }

    async function openPasswordDialog(user: UserRow) {
        passwordTarget.value = user
        passwordOpen.value = true
    }

    async function openRoleDialog(userId: string | number) {
        const response = await getUserAuthRoles(userId)
        roleTargetUser.value = response.user
        roleOptionsForUser.value = response.roles || []
        roleOpen.value = true
    }

    async function submitForm(payload: UserFormPayload) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.nickName?.trim()) {
                throw new Error('请输入昵称')
            }
            if (!payload.userName?.trim()) {
                throw new Error('请输入用户名')
            }
            if (!payload.userId && !payload.password) {
                throw new Error('请输入初始密码')
            }

            if (payload.userId) {
                await updateUser(payload)
            } else {
                await createUser(payload)
            }
            formOpen.value = false
            await fetchUsers()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存用户失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function submitPasswordReset(password: string) {
        if (!passwordTarget.value) return
        passwordSaving.value = true
        errorMessage.value = ''
        try {
            await resetUserPassword(passwordTarget.value.userId, password)
            passwordOpen.value = false
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '重置密码失败'
            throw error
        } finally {
            passwordSaving.value = false
        }
    }

    async function submitRoleAssignment(roleIds: Array<string | number>) {
        if (!roleTargetUser.value?.userId) return
        roleSaving.value = true
        errorMessage.value = ''
        try {
            await updateUserAuthRoles(roleTargetUser.value.userId, roleIds)
            roleOpen.value = false
            await fetchUsers()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存角色分配失败'
            throw error
        } finally {
            roleSaving.value = false
        }
    }

    async function removeUser(userId: string | number) {
        await deleteUser(userId)
        await fetchUsers()
    }

    function closeForm() {
        formOpen.value = false
    }

    function closeDetail() {
        detailOpen.value = false
        detailModel.value = null
        detailPostOptions.value = []
        detailRoleOptions.value = []
    }

    function closePasswordDialog() {
        passwordOpen.value = false
        passwordTarget.value = null
    }

    function closeRoleDialog() {
        roleOpen.value = false
        roleTargetUser.value = null
        roleOptionsForUser.value = []
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.userName = ''
        query.phonenumber = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        passwordSaving,
        roleSaving,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        detailOpen,
        passwordOpen,
        roleOpen,
        formTitle,
        formModel,
        detailModel,
        detailPostOptions,
        detailRoleOptions,
        passwordTarget,
        roleTargetUser,
        roleOptionsForUser,
        deptOptions,
        postOptions,
        roleOptions,
        fetchUsers,
        toggleStatus,
        openCreateForm,
        openEditForm,
        openDetail,
        openPasswordDialog,
        openRoleDialog,
        submitForm,
        submitPasswordReset,
        submitRoleAssignment,
        removeUser,
        closeForm,
        closeDetail,
        closePasswordDialog,
        closeRoleDialog,
        resetFilters
    }
}
