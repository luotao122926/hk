import {computed, reactive, ref} from 'vue'
import {cleanOperlogs, deleteOperlog, listOperlogs, type OperlogRow} from '@hk/core'

export function useSystemOperlogs() {
    const loading = ref(false)
    const cleaning = ref(false)
    const deleting = ref(false)
    const errorMessage = ref('')
    const rows = ref<OperlogRow[]>([])
    const total = ref(0)
    const detailOpen = ref(false)
    const detailModel = ref<OperlogRow | null>(null)
    const selectedIds = ref<Array<string | number>>([])

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        operIp: '',
        title: '',
        operName: '',
        businessType: '',
        status: '',
        beginTime: '',
        endTime: '',
        orderByColumn: 'operTime',
        isAsc: 'descending'
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchOperlogs() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listOperlogs(query)
            rows.value = response.rows || []
            total.value = response.total || 0
            selectedIds.value = []
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取操作日志失败'
        } finally {
            loading.value = false
        }
    }

    function openDetail(row: OperlogRow) {
        detailModel.value = row
        detailOpen.value = true
    }

    async function removeOperlog(operId: string | number) {
        deleting.value = true
        try {
            await deleteOperlog(operId)
            await fetchOperlogs()
        } finally {
            deleting.value = false
        }
    }

    async function cleanAllOperlogs() {
        cleaning.value = true
        try {
            await cleanOperlogs()
            await fetchOperlogs()
        } finally {
            cleaning.value = false
        }
    }

    function closeDetail() {
        detailOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.operIp = ''
        query.title = ''
        query.operName = ''
        query.businessType = ''
        query.status = ''
        query.beginTime = ''
        query.endTime = ''
        query.orderByColumn = 'operTime'
        query.isAsc = 'descending'
    }

    return {
        loading,
        cleaning,
        deleting,
        errorMessage,
        rows,
        total,
        query,
        selectedIds,
        hasRows,
        detailOpen,
        detailModel,
        fetchOperlogs,
        openDetail,
        removeOperlog,
        cleanAllOperlogs,
        closeDetail,
        resetFilters
    }
}
