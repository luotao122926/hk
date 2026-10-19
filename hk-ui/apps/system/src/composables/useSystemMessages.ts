import {computed, reactive, ref} from 'vue'
import {listMessageOutboxes, type MessageOutboxRow, resendMessageOutbox} from '@hk/core'

export function useSystemMessages() {
    const loading = ref(false)
    const resending = ref(false)
    const errorMessage = ref('')
    const rows = ref<MessageOutboxRow[]>([])
    const total = ref(0)

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        messageId: '',
        businessType: '',
        topic: '',
        channel: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchMessages() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listMessageOutboxes(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取消息列表失败'
        } finally {
            loading.value = false
        }
    }

    async function resendMessage(outboxId: string | number) {
        resending.value = true
        try {
            await resendMessageOutbox(outboxId)
            await fetchMessages()
        } finally {
            resending.value = false
        }
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.messageId = ''
        query.businessType = ''
        query.topic = ''
        query.channel = ''
        query.status = ''
    }

    return {
        loading,
        resending,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        fetchMessages,
        resendMessage,
        resetFilters
    }
}

