import {computed, reactive, ref} from 'vue'
import {createNotice, deleteNotice, getNotice, listNotices, type NoticeRow, updateNotice} from '@hk/core'

function createEmptyNotice(): NoticeRow {
    return {
        noticeId: undefined,
        noticeTitle: '',
        noticeType: '1',
        noticeContent: '',
        status: '0'
    }
}

export function useSystemNotices() {
    const loading = ref(false)
    const saving = ref(false)
    const errorMessage = ref('')
    const rows = ref<NoticeRow[]>([])
    const total = ref(0)
    const formOpen = ref(false)
    const formTitle = ref('新增公告')
    const formModel = ref<NoticeRow>(createEmptyNotice())

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        noticeTitle: '',
        createBy: '',
        noticeType: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchNotices() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listNotices(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取公告列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增公告'
        formModel.value = createEmptyNotice()
        formOpen.value = true
    }

    async function openEditForm(noticeId: string | number) {
        formTitle.value = '编辑公告'
        const response = await getNotice(noticeId)
        formModel.value = {
            ...createEmptyNotice(),
            ...response.data
        }
        formOpen.value = true
    }

    async function submitForm(payload: NoticeRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.noticeTitle?.trim()) {
                throw new Error('请输入公告标题')
            }
            if (!payload.noticeType?.trim()) {
                throw new Error('请选择公告类型')
            }

            if (payload.noticeId) {
                await updateNotice(payload)
            } else {
                await createNotice(payload)
            }
            formOpen.value = false
            await fetchNotices()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存公告失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removeNotice(noticeId: string | number) {
        await deleteNotice(noticeId)
        await fetchNotices()
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.noticeTitle = ''
        query.createBy = ''
        query.noticeType = ''
    }

    return {
        loading,
        saving,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        fetchNotices,
        openCreateForm,
        openEditForm,
        submitForm,
        removeNotice,
        closeForm,
        resetFilters
    }
}

