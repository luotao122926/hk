import {computed, reactive, ref} from 'vue'
import {cleanOperlogs, listOperlogs, type OperlogRow} from '@hk/core'

export function useSystemOperlogs() {
    const loading = ref(false)
    const cleaning = ref(false)
    const errorMessage = ref('')
    const rows = ref<OperlogRow[]>([])
    const total = ref(0)
    const detailOpen = ref(false)
    const detailModel = ref<OperlogRow | null>(null)

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        operIp: '',
        title: '',
        operName: '',
        businessType: '',
        status: '',
        beginTime: '',
        endTime: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchOperlogs() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listOperlogs(query)
            rows.value = response.rows || []
            total.value = response.total || 0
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
    }

    return {
        loading,
        cleaning,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        detailOpen,
        detailModel,
        fetchOperlogs,
        openDetail,
        cleanAllOperlogs,
        closeDetail,
        resetFilters
    }
}

