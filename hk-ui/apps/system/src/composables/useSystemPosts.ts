import {computed, reactive, ref} from 'vue'
import {createPost, deletePost, getPost, listPosts, type PostRow, updatePost} from '@hk/core'

function createEmptyPost(): PostRow {
    return {
        postId: undefined,
        postCode: '',
        postName: '',
        postSort: 0,
        status: '0',
        remark: ''
    }
}

export function useSystemPosts() {
    const loading = ref(false)
    const saving = ref(false)
    const errorMessage = ref('')
    const rows = ref<PostRow[]>([])
    const total = ref(0)
    const formOpen = ref(false)
    const formTitle = ref('新增岗位')
    const formModel = ref<PostRow>(createEmptyPost())

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        postCode: '',
        postName: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchPosts() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listPosts(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取岗位列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增岗位'
        formModel.value = createEmptyPost()
        formOpen.value = true
    }

    async function openEditForm(postId: string | number) {
        formTitle.value = '编辑岗位'
        const response = await getPost(postId)
        formModel.value = {
            ...createEmptyPost(),
            ...response.data
        }
        formOpen.value = true
    }

    async function submitForm(payload: PostRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.postName?.trim()) {
                throw new Error('请输入岗位名称')
            }
            if (!payload.postCode?.trim()) {
                throw new Error('请输入岗位编码')
            }
            if (payload.postSort === undefined || payload.postSort === null) {
                throw new Error('请输入岗位顺序')
            }

            if (payload.postId) {
                await updatePost(payload)
            } else {
                await createPost(payload)
            }
            formOpen.value = false
            await fetchPosts()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存岗位失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removePost(postId: string | number) {
        await deletePost(postId)
        await fetchPosts()
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.postCode = ''
        query.postName = ''
        query.status = ''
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
        fetchPosts,
        openCreateForm,
        openEditForm,
        submitForm,
        removePost,
        closeForm,
        resetFilters
    }
}

