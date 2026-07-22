import {computed, reactive, ref} from 'vue'
import {cleanLogininfors, deleteLogininfor, listLogininfors, type LogininforRow, unlockLogininfor} from '@hk/core'

export function useSystemLogininfors() {
    const loading = ref(false)
    const cleaning = ref(false)
    const deleting = ref(false)
    const unlocking = ref(false)
    const errorMessage = ref('')
    const rows = ref<LogininforRow[]>([])
    const total = ref(0)
    const selectedIds = ref<Array<string | number>>([])
    const selectedUserNames = ref<string[]>([])

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        ipaddr: '',
        userName: '',
        status: '',
        beginTime: '',
        endTime: '',
        orderByColumn: 'accessTime',
        isAsc: 'descending'
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchLogininfors() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listLogininfors(query)
            rows.value = response.rows || []
            total.value = response.total || 0
            selectedIds.value = []
            selectedUserNames.value = []
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取登录日志失败'
        } finally {
            loading.value = false
        }
    }

    async function removeLogininfor(infoId: string | number) {
        deleting.value = true
        try {
            await deleteLogininfor(infoId)
            await fetchLogininfors()
        } finally {
            deleting.value = false
        }
    }

    async function cleanAllLogininfors() {
        cleaning.value = true
        try {
            await cleanLogininfors()
            await fetchLogininfors()
        } finally {
            cleaning.value = false
        }
    }

    async function unlockUser(userName: string) {
        unlocking.value = true
        try {
            await unlockLogininfor(userName)
        } finally {
            unlocking.value = false
        }
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.ipaddr = ''
        query.userName = ''
        query.status = ''
        query.beginTime = ''
        query.endTime = ''
        query.orderByColumn = 'accessTime'
        query.isAsc = 'descending'
    }

    return {
        loading,
        cleaning,
        deleting,
        unlocking,
        errorMessage,
        rows,
        total,
        query,
        selectedIds,
        selectedUserNames,
        hasRows,
        fetchLogininfors,
        removeLogininfor,
        cleanAllLogininfors,
        unlockUser,
        resetFilters
    }
}
