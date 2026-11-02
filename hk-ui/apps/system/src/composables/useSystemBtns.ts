import {computed, reactive, ref, shallowRef} from 'vue'
import {type BtnRow, createBtn, deleteBtn, getBtn, listBtns, listPageOptions, type PageRow, updateBtn} from '@hk/core'

const emptyBtn = (): BtnRow => ({pageId: '', btnName: '', orderNum: 0, status: '0', remark: ''})

export function useSystemBtns() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const errorMessage = shallowRef('')
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增按钮')
    const rows = ref<BtnRow[]>([])
    const formModel = ref<BtnRow>(emptyBtn())
    const pageOptions = ref<PageRow[]>([])
    const pageOptionsHasMore = ref(false)
    const pageOptionsLoadingMore = ref(false)
    let pageOptionsPage = 1
    const query = reactive({pageNum: 1, pageSize: 10, btnName: '', pageId: '' as string | number, status: ''})
    const hasRows = computed(() => rows.value.length > 0)
    let optionsLoaded = false
    let optionsRequest: Promise<void> | null = null

    async function loadOptions() {
        if (optionsLoaded) {
            return
        }
        if (optionsRequest) {
            return optionsRequest
        }

        optionsRequest = (async () => {
            const response = await listPageOptions()
            pageOptions.value = response.data || []
            pageOptionsHasMore.value = response.hasMore === true
            pageOptionsPage = response.pageNum || 1
            optionsLoaded = true
        })()
        try {
            await optionsRequest
        } finally {
            optionsRequest = null
        }
    }

    async function fetchBtns() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listBtns(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取按钮列表失败'
        } finally {
            loading.value = false
        }
    }

    async function openCreateForm() {
        await loadOptions()
        formTitle.value = '新增按钮'
        formModel.value = emptyBtn()
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        const [, response] = await Promise.all([
            loadOptions(),
            getBtn(id)
        ])
        formTitle.value = '编辑按钮'
        formModel.value = {...emptyBtn(), ...response.data}
        formOpen.value = true
    }

    async function submitForm(data: BtnRow) {
        saving.value = true
        try {
            const payload = {...data, btnName: data.btnName.trim(), pageId: data.pageId || undefined}
            payload.btnId ? await updateBtn(payload) : await createBtn(payload)
            formOpen.value = false
            await fetchBtns()
        } finally {
            saving.value = false
        }
    }

    async function removeBtn(id: string | number) {
        await deleteBtn(id)
        await fetchBtns()
    }

    async function loadMorePageOptions() {
        if (pageOptionsLoadingMore.value || !pageOptionsHasMore.value) {
            return
        }
        pageOptionsLoadingMore.value = true
        try {
            const response = await listPageOptions({}, pageOptionsPage + 1)
            pageOptions.value = [...pageOptions.value, ...(response.data || [])]
            pageOptionsPage = response.pageNum || pageOptionsPage + 1
            pageOptionsHasMore.value = response.hasMore === true
        } finally {
            pageOptionsLoadingMore.value = false
        }
    }

    function resetFilters() {
        query.pageNum = 1
        query.btnName = ''
        query.pageId = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        errorMessage,
        total,
        rows,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        pageOptions,
        pageOptionsHasMore,
        pageOptionsLoadingMore,
        loadMorePageOptions,
        loadOptions,
        fetchBtns,
        openCreateForm,
        openEditForm,
        submitForm,
        removeBtn,
        resetFilters,
        closeForm: () => {
            formOpen.value = false
        }
    }
}
