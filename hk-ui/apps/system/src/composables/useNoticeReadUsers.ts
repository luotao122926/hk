import {computed, reactive, ref} from 'vue'
import {listNoticeReadUsers, type NoticeReadUserRow, type NoticeRow} from '@hk/core'

export function useNoticeReadUsers() {
    const open = ref(false)
    const loading = ref(false)
    const errorMessage = ref('')
    const title = ref('')
    const rows = ref<NoticeReadUserRow[]>([])
    const total = ref(0)
    const currentNotice = ref<NoticeRow | null>(null)

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        noticeId: '',
        searchValue: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listNoticeReadUsers(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取已读用户失败'
        } finally {
            loading.value = false
        }
    }

    async function openDialog(notice: NoticeRow) {
        currentNotice.value = notice
        title.value = notice.noticeTitle || '公告'
        query.noticeId = String(notice.noticeId || '')
        query.searchValue = ''
        query.pageNum = 1
        open.value = true
        await fetchRows()
    }

    function closeDialog() {
        open.value = false
        rows.value = []
        total.value = 0
        errorMessage.value = ''
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.searchValue = ''
    }

    return {
        open,
        loading,
        errorMessage,
        title,
        rows,
        total,
        query,
        hasRows,
        fetchRows,
        openDialog,
        closeDialog,
        resetFilters
    }
}

