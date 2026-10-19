import {computed, reactive, ref} from 'vue'
import {
    cancelAllRoleUsers,
    cancelRoleUser,
    getRole,
    listAllocatedRoleUsers,
    listUnallocatedRoleUsers,
    type RoleRow,
    type RoleUserRow,
    selectAllRoleUsers
} from '@hk/core'

export function useSystemRoleUsers(roleId: string) {
    const loading = ref(false)
    const syncing = ref(false)
    const errorMessage = ref('')
    const role = ref<RoleRow | null>(null)
    const allocatedRows = ref<RoleUserRow[]>([])
    const candidateRows = ref<RoleUserRow[]>([])
    const allocatedTotal = ref(0)
    const candidateTotal = ref(0)
    const selectedAllocatedIds = ref<Array<string | number>>([])
    const selectedCandidateIds = ref<Array<string | number>>([])

    const allocatedQuery = reactive({
        pageNum: 1,
        pageSize: 10,
        roleId,
        userName: '',
        phonenumber: ''
    })

    const candidateQuery = reactive({
        pageNum: 1,
        pageSize: 10,
        roleId,
        userName: '',
        phonenumber: ''
    })

    const hasAllocatedRows = computed(() => allocatedRows.value.length > 0)
    const hasCandidateRows = computed(() => candidateRows.value.length > 0)

    async function fetchRole() {
        const response = await getRole(roleId)
        role.value = response.data || null
    }

    async function fetchAllocatedUsers() {
        const response = await listAllocatedRoleUsers(allocatedQuery)
        allocatedRows.value = response.rows || []
        allocatedTotal.value = response.total || 0
    }

    async function fetchCandidateUsers() {
        const response = await listUnallocatedRoleUsers(candidateQuery)
        candidateRows.value = response.rows || []
        candidateTotal.value = response.total || 0
    }

    async function fetchAll() {
        loading.value = true
        errorMessage.value = ''
        try {
            await Promise.all([
                fetchRole(),
                fetchAllocatedUsers(),
                fetchCandidateUsers()
            ])
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取角色用户数据失败'
        } finally {
            loading.value = false
        }
    }

    async function removeUser(userId: string | number) {
        syncing.value = true
        errorMessage.value = ''
        try {
            await cancelRoleUser(roleId, userId)
            await Promise.all([fetchAllocatedUsers(), fetchCandidateUsers()])
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '移除角色用户失败'
            throw error
        } finally {
            syncing.value = false
        }
    }

    async function removeSelectedUsers() {
        if (!selectedAllocatedIds.value.length) {
            return
        }
        syncing.value = true
        errorMessage.value = ''
        try {
            await cancelAllRoleUsers(roleId, selectedAllocatedIds.value)
            selectedAllocatedIds.value = []
            await Promise.all([fetchAllocatedUsers(), fetchCandidateUsers()])
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '批量移除角色用户失败'
            throw error
        } finally {
            syncing.value = false
        }
    }

    async function assignSelectedUsers() {
        if (!selectedCandidateIds.value.length) {
            return
        }
        syncing.value = true
        errorMessage.value = ''
        try {
            await selectAllRoleUsers(roleId, selectedCandidateIds.value)
            selectedCandidateIds.value = []
            await Promise.all([fetchAllocatedUsers(), fetchCandidateUsers()])
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '批量分配角色用户失败'
            throw error
        } finally {
            syncing.value = false
        }
    }

    function resetAllocatedFilters() {
        allocatedQuery.pageNum = 1
        allocatedQuery.pageSize = 10
        allocatedQuery.userName = ''
        allocatedQuery.phonenumber = ''
    }

    function resetCandidateFilters() {
        candidateQuery.pageNum = 1
        candidateQuery.pageSize = 10
        candidateQuery.userName = ''
        candidateQuery.phonenumber = ''
    }

    return {
        loading,
        syncing,
        errorMessage,
        role,
        allocatedRows,
        candidateRows,
        allocatedTotal,
        candidateTotal,
        allocatedQuery,
        candidateQuery,
        selectedAllocatedIds,
        selectedCandidateIds,
        hasAllocatedRows,
        hasCandidateRows,
        fetchAll,
        fetchAllocatedUsers,
        fetchCandidateUsers,
        removeUser,
        removeSelectedUsers,
        assignSelectedUsers,
        resetAllocatedFilters,
        resetCandidateFilters
    }
}

